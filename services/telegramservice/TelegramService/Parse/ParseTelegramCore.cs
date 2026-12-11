using System;
using System.Collections.Concurrent;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using Contracts.Infrastructure;
using Contracts.Parse;
using DTOs.DTO;
using TelegramService.Infrastructure;
using TelegramService.Setting;
using TL;

namespace TelegramService.Parse
{
    internal class ParseTelegramCore : IAsyncDisposable
    {
        private ClientBase? _clientBase;
        private TopicsKafka _topicsKafka;
        private ParseGroupOptions _parseOptions;
        private PostgreStoreOptions _postgreOptions;
        private CancellationTokenSource _cancellationTokenSource;
        private ConcurrentQueue<ChatBase> _chatBaseCache;
        private string? _pathToDirMedia = null;
        private string? _pathToDirProfilePhoto = null;
        private HandlerDTO? _handlerDTO = null;
        private ApiClient _apiClient;
        private ConcurrentDictionary<long, byte> _detectChannelPrivateDict;
        private EventHandler<Log>? _clientLogHandler;
        private readonly long _handlerId;
        private readonly List<Task> _tasksOfHandler;


        public ClientBase ClientBase => _clientBase!;
        public TopicsKafka TopicsKafka => _topicsKafka;
        public long HandlerId => _handlerId;
        public CancellationToken CancellationToken => _cancellationTokenSource.Token;
        public ParseGroupOptions ParseOptions => _parseOptions;
        public ApiClient ApiClient => _apiClient;
        public long? IdUser => _clientBase?.User?.ID;
        public readonly Func<IKafkaMessageCreator, Task> KafkaSendMessage;
        public readonly ILogger Logger;

        public ParseTelegramCore(PostgreStoreOptions options, Func<IKafkaMessageCreator, Task> kafkaSendMessage, Dictionary<string, string> topics,
        long handlerId, ILogger logger, ParseGroupOptions parseOptions, HttpClient httpClient)
        {
            KafkaSendMessage = kafkaSendMessage;
            Logger = logger;

            _clientLogHandler = (sender, e) =>
            {
                Logger.Log(e);
            };

            _parseOptions = parseOptions;
            _postgreOptions = options;
            _handlerId = handlerId;
            _cancellationTokenSource = new CancellationTokenSource();
            _topicsKafka = new TopicsKafka(topics);
            _apiClient = new ApiClient(httpClient);
            _chatBaseCache = new ConcurrentQueue<ChatBase>();
            _detectChannelPrivateDict = new ConcurrentDictionary<long, byte>();
            _tasksOfHandler = new List<Task>();
        }

        //=================== Queue ======================================

        public void AddChatQueue(ChatBase chatBase)
        {
            _chatBaseCache.Enqueue(chatBase);
        }

        public bool IsContainsQueue(long idGroup)
        {
            return _chatBaseCache.Select(x => x.ID).Contains(idGroup);
        }

        //================== Saved State =================================

        public async Task AddOrUpdateAccessHash(long? idUser, long? idGroup, long access_hash)
        {
            if (idUser is null)
            {
                throw new Exception("For access-hash idUser is not must is null");
            }
            if (idGroup is null)
            {
                throw new Exception("For access-hash idGroup is not must is null");
            }
            await _apiClient.postAccessHash(new AccessHashDTO()
            {
                IdUser = (long)idUser,
                IdGroup = (long)idGroup,
                Hash = access_hash
            });
        }

        public async Task RemoveFromAccessHash(long? idUser, long? idGroup)
        {
            if (idUser is null)
            {
                throw new Exception("For access-hash idUser is not must is null");
            }
            if (idGroup is null)
            {
                throw new Exception("For access-hash idGroup is not must is null");
            }
            await _apiClient.deleteByIdUserAndIdGroup((long)idUser, (long)idGroup);
        }

        public bool TryDequeue(out ChatBase? chatBase)
        {
            return _chatBaseCache.TryDequeue(out chatBase);
        }

        public async Task<AccessHashDTO?> GetByIdGroupAccessHash(long? idUser, long? idGroup)
        {
            if (idUser is null)
            {
                throw new Exception("For access-hash idUser is not must is null");
            }

            if (idGroup is null)
            {
                throw new Exception("For access-hash idGroup is not must is null");
            }
            return await _apiClient.getAccessHash((long)idUser, (long)idGroup);
        }

        //============================= Detect channel Private =======================

        public bool ContainsDetectChannelPrivate(long idChat)
        {
            return _detectChannelPrivateDict.ContainsKey(idChat);
        }

        public bool TryAddDetectChannelPrivate(long idChat)
        {
            return _detectChannelPrivateDict.TryAdd(idChat, 0);
        }

        //============================== Parse =======================================
        public bool isParseMessage()
        {
            if ((!(bool)_parseOptions.ParseMessageOnEntities! && !(bool)_parseOptions.ParseMessageOnMessages! &&
            !(bool)_parseOptions.ParseMessageOnProperties! && !(bool)_parseOptions.ParseMessageOnReactions! &&
            !(bool)_parseOptions.ParseMessageOnReactionsGeneral! && !(bool)_parseOptions.ParseMessageOnUsers!) ||
            !(bool)_parseOptions.ParseMessage!)
            {
                return false;
            }
            return true;
        }

        private void InitializeClientBase(HandlerDTO handler)
        {
            var config = new Func<string, string?>(x =>
            {
                return x switch
                {
                    "api_id" => handler.ApiId.ToString(),
                    "api_hash" => handler.Hash,
                    "phone_number" => handler.Phone,
                    "verification_code" => throw new Exception("verification_code"),
                    "password" => throw new Exception("password"),
                    _ => null
                };
            });

            _clientBase = new ClientBase(config, _postgreOptions);
            _clientBase.ClientLogEvent += _clientLogHandler;
        }

        //============================== General =======================================
        public async Task PreStart()
        {
            _handlerDTO = await _apiClient.GetHandlersById(_handlerId);
            if (_handlerDTO is null)
            {
                throw new Exception(message: $"Handler with id-{_handlerId} not found");
            }

            if(_handlerDTO.Category != HandlerCategory.PARSE_GROUP)
            {
                throw new Exception(message: $"Handler with id-{_handlerId} and category {_handlerDTO.Category} is not permissed");
            }
            InitializeClientBase(_handlerDTO);
            if (_clientBase is null)
            {
                throw new Exception(message: $"ClientBase is must not null");
            }

            var fullNameUser = await _clientBase.Login();
            Logger.Log(new Log()
            {
                Message = $"Вы вошли как: {fullNameUser}",
                LogDT = DateTime.UtcNow,
                Level = Levels.INFO
            });

            if (!string.IsNullOrEmpty(_handlerDTO.DirectoryForMedia))
            {
                if (Directory.Exists(_handlerDTO.DirectoryForMedia))
                {
                    _pathToDirMedia = _handlerDTO.DirectoryForMedia;
                }
                else
                {
                    Logger.Log(new Log()
                    {
                        Message = $"Директория для медиа [DirectoryForMedia = {_handlerDTO.DirectoryForMedia}] не существует",
                        LogDT = DateTime.UtcNow,
                        Level = Levels.WARNING
                    });
                }
            }
            if (!string.IsNullOrEmpty(_handlerDTO.DirectoryForUserPhoto))
            {
                if (Directory.Exists(_handlerDTO.DirectoryForUserPhoto))
                {
                    _pathToDirProfilePhoto = _handlerDTO.DirectoryForUserPhoto;
                }
                else
                {
                    Logger.Log(new Log()
                    {
                        Message = $"Директория для фото пользователей [DirectoryForUserPhoto = {_handlerDTO.DirectoryForUserPhoto}] не существует",
                        LogDT = DateTime.UtcNow,
                        Level = Levels.WARNING
                    });
                }
            }
            _topicsKafka.TryAnyTopic();
        }

        //============================== Tasks =======================================
        public void AddTask(Func<Task> action)
        {
            _tasksOfHandler.Add(Task.Run(action));
        }

        public async ValueTask DisposeAsync()
        {
            _cancellationTokenSource.Cancel();
            if (_clientBase != null)
            {
                if (_clientLogHandler != null)
                {
                    _clientBase.ClientLogEvent -= _clientLogHandler;
                }
                await _clientBase.DisposeAsync();
            }

            await Task.WhenAll(_tasksOfHandler);
            _chatBaseCache.Clear();
        }
    }
}