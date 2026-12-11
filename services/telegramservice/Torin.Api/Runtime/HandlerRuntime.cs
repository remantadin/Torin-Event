using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using Contracts.Infrastructure;
using Contracts.Parse;

namespace Torin.Api.Runtime
{
    public sealed class HandlerRuntime
    {
        public long HandlerId { get; }

        public Guid OperationId { get; }

        private readonly IParse _parser;

        public HandlerRuntime(long handlerId, Guid operationId, IParse parser)
        {
            HandlerId = handlerId;
            OperationId = operationId;
            _parser = parser;
        }

        public async Task Start(EventHandler<Log> eventHandler)
        {
            SubscribeLog(eventHandler);
            await _parser.Start();
        }

        public async Task Stop(EventHandler<Log> eventHandler)
        {
            await _parser.Stop();
            UnSubscribeLog(eventHandler);
        }

        private void SubscribeLog(EventHandler<Log> eventHandler)
        {
            _parser.GetLogger().LogEvent += eventHandler;
        }

        private void UnSubscribeLog(EventHandler<Log> eventHandler)
        {
            _parser.GetLogger().LogEvent += eventHandler;
        }
    }
}