using System;
using System.Collections.Generic;
using System.Linq;
using System.Text.Json;
using System.Text.Json.Serialization;
using System.Threading.Tasks;
using Contracts.Infrastructure;
using Torin.Api.Models;
using Torin.Api.Models.Commands;
using Torin.Api.Runtime;

namespace Torin.Api.Services
{
    public interface ICommandDispatcher
    {
        Task DispatchAsync(string payload, string type, CancellationToken cancellationToken);
    }

    public sealed class CommandDispatcher : ICommandDispatcher
    {
        private readonly IHandlerRuntimeManager _runtimeManager;

        private readonly ITelegramSessionManager _sessionMananger;

        private readonly JsonSerializerOptions _jsonOptions;

        public CommandDispatcher(IHandlerRuntimeManager runtimeManager, ITelegramSessionManager sessionMananger)
        {
            _runtimeManager = runtimeManager;

            _jsonOptions = new JsonSerializerOptions(JsonSerializerDefaults.Web)
            {
                PropertyNameCaseInsensitive = true
            };

            _sessionMananger = sessionMananger;
        }

        public async Task DispatchAsync(string payload, string type, CancellationToken cancellationToken)
        {
            switch (type)
            {
                case "START_HANDLER":

                    var start = JsonSerializer.Deserialize<StartHandlerCommand>(payload, _jsonOptions) ??
                    throw new InvalidOperationException();
                    await _runtimeManager.RunCommandAsync(start, Command.START);
                    break;

                case "STOP_HANDLER":

                    var stop = JsonSerializer.Deserialize<StopHandlerCommand>(payload, _jsonOptions) ??
                    throw new InvalidOperationException();

                    await _runtimeManager.RunCommandAsync(stop, Command.STOP);

                    break;

                case "START_SESSION":

                    var startSession = JsonSerializer.Deserialize<StartSessionCommand>(payload, _jsonOptions) ??
                    throw new InvalidOperationException();

                    await _sessionMananger.StartAsync(startSession);

                    break;

                case "STOP_SESSION":

                    var stopSession = JsonSerializer.Deserialize<StopSessionCommand>(payload, _jsonOptions) ??
                    throw new InvalidOperationException();

                    await _sessionMananger.CancelAsync(stopSession);

                    break;

                case "RESPONSE_SESSION":

                    var value = JsonSerializer.Deserialize<ResponseSessionCommand>(payload, _jsonOptions) ??
                    throw new InvalidOperationException();

                    _sessionMananger.ProvideValue(value);

                    break;

                default:

                    throw new InvalidOperationException($"Unknown command: {type}");
            }
        }
    }
}