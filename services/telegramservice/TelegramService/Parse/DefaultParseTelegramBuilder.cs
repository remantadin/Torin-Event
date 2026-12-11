using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using Contracts.Infrastructure;
using Contracts.Parse;
using TelegramService.Contract;
using TelegramService.Setting;
using static TelegramService.Contract.IParseTelegram;

namespace TelegramService.Parse
{
    public class DefaultParseTelegramBulder : IBuilder
    {
        private Func<IKafkaMessageCreator, Task>? _kafkaSendMessage;
        private long? _handlerId;
        private HttpClient? _httpClient;
        private Dictionary<string, string>? _topics;
        private ParseGroupOptions? _parseOptions;
        private PostgreStoreOptions? _postgreOptions;

        public IBuilder SetKafkaSendMessage(Func<IKafkaMessageCreator, Task> kafkaSendMessage)
        {
            _kafkaSendMessage = kafkaSendMessage;
            return this;
        }

        public IBuilder SetHandlerId(long handlerId)
        {
            _handlerId = handlerId;
            return this;
        }

        public IBuilder SetHttpClient(HttpClient httpClient)
        {
            _httpClient = httpClient;
            return this;
        }

        public IBuilder SetKafkaTopics(Dictionary<string, string> topics)
        {
            _topics = topics;
            return this;
        }

        public IBuilder SetParseOptions(ParseGroupOptions parseOptions)
        {
            _parseOptions = parseOptions;
            return this;
        }

        public IBuilder SetPostgreOptions(PostgreStoreOptions postgreStoreOptions)
        {
            _postgreOptions = postgreStoreOptions;
            return this;
        }

        public IParseTelegram Build()
        {
            if (_kafkaSendMessage is null)
            {
                throw new Exception("KafkaSendMessage for Parse not must be is null");
            }
            if (!_handlerId.HasValue)
            {
                throw new Exception("HandlerId for Parse not must be is null");
            }
            if (_httpClient is null)
            {
                throw new Exception("HttpClient for Parse not must be is null");
            }
            if (_topics is null)
            {
                throw new Exception("Topics for Parse not must be is null");
            }
            if (_parseOptions is null)
            {
                throw new Exception("HttpClient for Parse not must be is null");
            }
            if (_postgreOptions is null)
            {
                throw new Exception("PostgreOptions for Parse not must be is null");
            }
            ILogger logger = new Logger((long)_handlerId);
            var parseTelegramCore = new ParseTelegramCore(_postgreOptions, _kafkaSendMessage, _topics, (long)_handlerId, logger,
             _parseOptions, _httpClient);
            return new ParseGroupGeneral((long)_handlerId, _parseOptions.DelayRestartM, logger, parseTelegramCore);
        }
    }
}