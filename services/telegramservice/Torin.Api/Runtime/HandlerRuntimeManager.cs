using System;
using System.Collections.Concurrent;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Contracts.Parse;
using DTOs.DTO;
using Microsoft.AspNetCore.SignalR;
using Newtonsoft.Json;
using TelegramService;
using TelegramService.Infrastructure;
using Serilog;
using Microsoft.Extensions.Options;
using Torin.Api.Settings;
using Contracts.Infrastructure;
using TelegramService.Contract;
using TelegramService.Setting;
using Torin.Api.Infrastructure;
using TL;
using Torin.Api.Models.Commands;
using Torin.Api.Runtime;
using Confluent.Kafka;
using Torin.Api.Models.Events;
using System.Runtime.InteropServices;
using Torin.Api.Services;
using Torin.Api.Models;
using System.Text.Json;
using System.Text.Json.Serialization;

namespace Torin.Api.Runtime
{
    public interface IHandlerRuntimeManager
    {
        Task RunCommandAsync(object command, Command type);
        IReadOnlyCollection<HandlerLease> GetLeases();
        Task StopLocallyAll();
    }
    public class HandlerRuntimeManager : IHandlerRuntimeManager
    {
        private readonly ConcurrentDictionary<long, HandlerRuntime> _parseStorage = new();
        private readonly WorkerIdentity _identity;
        private readonly Dictionary<string, string> _topics;
        private readonly IWebHostEnvironment _env;
        private readonly IPublisher _publisher;
        private readonly ParseGroupOptions _parseOptions;
        private readonly IConfiguration _configuration;
        private readonly IHttpClientFactory _httpClientFactory;
        private readonly string _topicForLogs;
        private readonly string _topicForEvents;
        private EventHandler<Contracts.Infrastructure.Log> _logsSenderHandler;
        private readonly ILogger<HandlerRuntimeManager> _logger;
        private readonly ConcurrentDictionary<string, SemaphoreSlim> _locks = new();
        private readonly PostgreStoreOptions _postgreOptions;

        public HandlerRuntimeManager(IPublisher publisher,
        IWebHostEnvironment env, IConfiguration configuration, IHttpClientFactory httpClientFactory, IOptions<KafkaTopicsOptions> options,
        IOptions<ParseGroupOptions> parseOptions, WorkerIdentity identity, ILogger<HandlerRuntimeManager> logger,
        IOptions<PostgreStoreOptions> postgreOptions)
        {
            _publisher = publisher;
            _identity = identity;
            _logger = logger;
            _env = env;
            _postgreOptions = postgreOptions.Value;
            _configuration = configuration;
            _httpClientFactory = httpClientFactory;
            _topicForLogs = _configuration["kafka:Topics:logs_handlers"] ?? "logs_handlers";
            _topicForEvents = _configuration["kafka:EventTopic"] ?? "telegram.events";
            _topics = options.Value.Topics;
            _parseOptions = parseOptions.Value;
            _logsSenderHandler = async (sender, e) =>
            {
                await LogsSender(sender, e);
            };
        }

        public async Task RunCommandAsync(object command, Command type)
        {
            if (type == Command.START && command is StartHandlerCommand startCommand)
            {
                await Running(startCommand);
            }
            else if (type == Command.STOP && command is StopHandlerCommand stopCommand)
            {
                await Stopping(stopCommand);
            }
        }

        public IReadOnlyCollection<HandlerLease> GetLeases()
        {
            return _parseStorage.Values
                .Select(x => new HandlerLease(x.HandlerId))
                .ToArray();
        }

        private async Task Running(StartHandlerCommand command)
        {
            if (_parseStorage.TryGetValue(command.HandlerId, out var existing))
            {
                await _publisher.PublishEventAsync(_topicForEvents, command.HandlerId.ToString(),
                HandlerEventType.HANDLER_STARTED.ToString(),
                    new HandlerStartedEvent(
                        Guid.NewGuid(),
                        command.OperationId,
                        command.HandlerId,
                        command.WorkerId,
                        DateTimeOffset.UtcNow
                    ));
                return;
            }
            try
            {
                var parser = InitializeParse(command.HandlerId);
                HandlerRuntime runtime = new HandlerRuntime(command.HandlerId, command.OperationId, parser);
                if (!_parseStorage.TryAdd(command.HandlerId, runtime))
                {
                    return;
                }
                await runtime.Start(_logsSenderHandler);
                await _publisher.PublishEventAsync(_topicForEvents, command.HandlerId.ToString(),
                HandlerEventType.HANDLER_STARTED.ToString(),
                new HandlerStartedEvent(
                    Guid.NewGuid(),
                    command.OperationId,
                    command.HandlerId,
                    command.WorkerId,
                    DateTimeOffset.UtcNow
                ));
            }
            catch (Exception ex)
            {
                await _publisher.PublishEventAsync(_topicForEvents, command.HandlerId.ToString(),
                HandlerEventType.HANDLER_FAILED.ToString(),
                    new HandlerFailedEvent(
                        Guid.NewGuid(),
                        command.OperationId,
                        command.HandlerId,
                        command.WorkerId,
                        ex.Message,
                        DateTimeOffset.UtcNow
                    ));
            }

        }

        private async Task Stopping(StopHandlerCommand command)
        {
            if (!_parseStorage.TryGetValue(command.HandlerId, out var runtime))
            {
                await _publisher.PublishEventAsync(_topicForEvents, command.HandlerId.ToString(),
                HandlerEventType.HANDLER_STOPPED.ToString(),
                new HandlerStoppedEvent(
                        Guid.NewGuid(),
                        command.OperationId,
                        command.HandlerId,
                        command.WorkerId,
                        DateTimeOffset.UtcNow
                    ));
                return;
            }

            try
            {
                await runtime.Stop(_logsSenderHandler);
                _parseStorage.Remove(command.HandlerId, out _);
                await _publisher.PublishEventAsync(_topicForEvents, command.HandlerId.ToString(),
                HandlerEventType.HANDLER_STOPPED.ToString(),
                new HandlerStoppedEvent(
                        Guid.NewGuid(),
                        command.OperationId,
                        command.HandlerId,
                        command.WorkerId,
                        DateTimeOffset.UtcNow
                    ));
            }
            catch (Exception ex)
            {
                await _publisher.PublishEventAsync(_topicForEvents, command.HandlerId.ToString(),
                HandlerEventType.HANDLER_FAILED.ToString(),
                    new HandlerFailedEvent(
                        Guid.NewGuid(),
                        command.OperationId,
                        command.HandlerId,
                        command.WorkerId,
                        ex.Message,
                        DateTimeOffset.UtcNow
                    ));
            }

        }

        private async Task stopLocally(long handlerId)
        {
            if (_parseStorage.TryGetValue(handlerId, out var runtime))
            {
                await runtime.Stop(_logsSenderHandler);
                _parseStorage.Remove(handlerId, out _);
            }
        }

        private IParse InitializeParse(long handlerId)
        {
            IParseTelegram parseTelegram = IParseTelegram.Builder()
                                        .SetKafkaSendMessage(KafkaSendMessageToTopic)
                                        .SetHandlerId(handlerId)
                                        .SetHttpClient(_httpClientFactory.CreateClient("managerService"))
                                        .SetKafkaTopics(_topics)
                                        .SetParseOptions(_parseOptions)
                                        .SetPostgreOptions(_postgreOptions)
                                        .Build();

            return parseTelegram;
        }

        private async Task KafkaSendMessageToTopic(IKafkaMessageCreator mess)
        {
            var createMess = mess.CreateQuery();
            if (createMess.type is not null && createMess.serializeObjects is not null)
            {
                await _publisher.PublishAsync(createMess.type, createMess.key,
                new KafkaObjectDTO(mode: createMess.mode, serializeObjects: createMess.serializeObjects));
            }
        }

        private async Task LogsSender(object? sender, Contracts.Infrastructure.Log e)
        {
            if (sender is Contracts.Parse.ILogger logger)
            {
                LogEntryDTO log = new LogEntryDTO()
                {
                    HandlerId = logger.GetHandlerId().ToString(),
                    InstanceId = _identity.WorkerId,
                    Message = $"[{e.Level}] {e.Message}",
                    FormatterTimestamp = $"{e.LogDT:yyyy-MM-dd HH:mm:ss}",
                    Timestamp = e.LogDT,
                    Level = e.Level.ToString()
                };
                var semaphore = _locks.GetOrAdd(logger.GetHandlerId().ToString(), _ => new SemaphoreSlim(1, 1));

                await semaphore.WaitAsync();
                try
                {
                    await _publisher.PublishAsync(_topicForLogs, logger.GetHandlerId().ToString(), log);
                }
                finally
                {
                    semaphore.Release();
                }
                if (e.Level == Levels.FATAL_ERROR)
                {
                    if (_parseStorage.TryGetValue(logger.GetHandlerId(), out var runtime))
                    {
                        await runtime.Stop(_logsSenderHandler);
                        _parseStorage.Remove(logger.GetHandlerId(), out _);
                        await _publisher.PublishEventAsync(_topicForEvents, logger.GetHandlerId().ToString(),
                        HandlerEventType.HANDLER_FAILED.ToString(),
                        new HandlerFailedEvent(
                            Guid.NewGuid(),
                            runtime.OperationId,
                            runtime.HandlerId,
                            _identity.WorkerId,
                            e.Message,
                            DateTimeOffset.UtcNow
                        ));
                    }
                }
            }
        }

        public async Task StopLocallyAll()
        {
            var tasks = _parseStorage.Keys
                .Select(stopLocally)
                .ToArray();

            await Task.WhenAll(tasks);
        }
    }
}