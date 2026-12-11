using System;
using System.Collections.Concurrent;
using System.Collections.Generic;
using System.Linq;
using System.Runtime.InteropServices;
using System.Threading.Tasks;
using DTOs.DTO;
using Microsoft.AspNetCore.SignalR;
using Microsoft.Extensions.Options;
using QRCoder;
using TelegramService;
using TelegramService.Setting;
using Torin.Api.Infrastructure;
using Torin.Api.Models;
using Torin.Api.Models.Commands;
using Torin.Api.Models.Events;
using Torin.Api.Services;

namespace Torin.Api.Runtime
{
    public interface ITelegramSessionManager
    {
        Task StartAsync(StartSessionCommand command);
        void ProvideValue(ResponseSessionCommand command);
        Task CancelAsync(StopSessionCommand command);

    }
    public class TelegramSessionManager : ITelegramSessionManager
    {
        private readonly ConcurrentDictionary<Guid, SessionOperation> _operations = new();
        private readonly ConcurrentDictionary<string, TaskCompletionSource<string>> _inputs = new();
        private readonly TimeSpan _operationTimeout = TimeSpan.FromMinutes(5);
        private readonly IPublisher _publisher;
        private readonly string _topicEvents;
        private readonly IWebHostEnvironment _env;
        private readonly PostgreStoreOptions _options;
        private readonly WorkerIdentity _identity;

        public TelegramSessionManager(IPublisher publisher, IConfiguration configuration, IWebHostEnvironment env,
        IOptions<PostgreStoreOptions> options, WorkerIdentity identity)
        {
            _publisher = publisher;
            _topicEvents = configuration["Kafka:EventTopic"] ?? "telegram.events";
            _env = env;
            _options = options.Value;
            _identity = identity;
        }

        public async Task StartAsync(StartSessionCommand command)
        {
            if (command.WorkerId != _identity.WorkerId)
            {
                return;
            }
            var operationCts = new CancellationTokenSource();

            operationCts.CancelAfter(_operationTimeout);

            var operation = new SessionOperation
            {
                OperationId = command.OperationId,
                WorkerId = command.WorkerId,
                Phone = command.Phone,
                ApiId = command.ApiId,
                Hash = command.Hash,
                WithQR = command.WithQR,
                Cancellation = operationCts,
                ExpiresAt = DateTimeOffset.UtcNow + _operationTimeout
            };

            try
            {
                if (!_operations.TryAdd(command.OperationId, operation))
                {
                    operationCts.Dispose();

                    throw new InvalidOperationException(
                        $"Operation {command.OperationId} already exists");
                }
                var config = CreateConfig(operation);

                var client = new ClientBase(config, _options);

                operation.Client = client;

                _ = RunAuthorizationAsync(operation);

            }
            catch (Exception ex)
            {
                await _publisher.PublishEventAsync(_topicEvents, operation.OperationId.ToString(),
                SessionEventType.SESSION_FAILED.ToString(),
                new SessionEvent(
                        Guid.NewGuid(),
                        SessionEventType.SESSION_FAILED,
                        null,
                        operation.OperationId,
                        ex.Message
                    ));
            }
        }

        private async Task RunAuthorizationAsync(SessionOperation operation)
        {
            try
            {
                string? result = string.Empty;
                if (operation.Client is null)
                {
                    throw new InvalidOperationException(
                    $"Operation {operation.OperationId} client is null");
                }
                if (operation.WithQR)
                {
                    result = await operation.Client!.LoginWithQR(async (qrtext, date) =>
                    {
                        using var qrGenerator = new QRCodeGenerator();
                        using var qrCodeData = qrGenerator.CreateQrCode(qrtext, QRCodeGenerator.ECCLevel.Q);
                        using var qrCode = new Base64QRCode(qrCodeData);
                        await _publisher.PublishEventAsync(_topicEvents, operation.OperationId.ToString(),
                        SessionEventType.SESSION_QR_CODE.ToString(),
                            new SessionEvent(
                                Guid.NewGuid(),
                                SessionEventType.SESSION_QR_CODE,
                                SessionStage.QR_CODE,
                                operation.OperationId,
                                $"data:image/png;base64,{qrCode.GetGraphic(3)}"
                            ));
                    }, operation.Cancellation.Token);
                }
                else
                {
                    result = await operation.Client.Login();
                }

                await _publisher.PublishEventAsync(_topicEvents, operation.OperationId.ToString(),
                SessionEventType.SESSION_SUCCESS.ToString(),
                new SessionEvent(
                        Guid.NewGuid(),
                        SessionEventType.SESSION_SUCCESS,
                        null,
                        operation.OperationId,
                        result
                    ));
            }
            catch (OperationCanceledException oe)
            {
                await _publisher.PublishEventAsync(_topicEvents, operation.OperationId.ToString(),
                SessionEventType.SESSION_CANCELED.ToString(),
                new SessionEvent(
                        Guid.NewGuid(),
                        SessionEventType.SESSION_CANCELED,
                        null,
                        operation.OperationId,
                        oe.Message
                    ));
            }
            catch (Exception ex)
            {
                await _publisher.PublishEventAsync(_topicEvents, operation.OperationId.ToString(),
                SessionEventType.SESSION_FAILED.ToString(),
                new SessionEvent(
                        Guid.NewGuid(),
                        SessionEventType.SESSION_FAILED,
                        null,
                        operation.OperationId,
                        ex.Message
                    ));
            }
            finally
            {
                await RemoveAsync(operation.OperationId);
            }
        }

        private Func<string, string?> CreateConfig(SessionOperation operation)
        {
            return request =>
            {
                return request switch
                {
                    "api_id" => operation.ApiId.ToString(),
                    "api_hash" => operation.Hash,
                    "phone_number" => operation.Phone,
                    "verification_code" => WaitForInput(operation, SessionStage.VERIFICATION_CODE)
                                            .GetAwaiter().GetResult(),
                    "password" => WaitForInput(operation, SessionStage.PASSWORD).GetAwaiter().GetResult(),
                    "name" => WaitForInput(operation, SessionStage.NAME).GetAwaiter().GetResult(),
                    "email" => WaitForInput(operation, SessionStage.EMAIL).GetAwaiter().GetResult(),
                    "email_verification_code" => WaitForInput(operation, SessionStage.EMAIL_VERIFICATION_CODE)
                                            .GetAwaiter().GetResult(),
                    _ => null
                };
            };
        }

        private async Task<string> WaitForInput(SessionOperation operation, SessionStage stage)
        {
            var key = CreateInputKey(operation.OperationId, stage.ToString());

            var tcs = _inputs.GetOrAdd(key, _ =>
            new TaskCompletionSource<string>(TaskCreationOptions.RunContinuationsAsynchronously));

            try
            {
                await _publisher.PublishEventAsync(_topicEvents, operation.OperationId.ToString(),
                    SessionEventType.SESSION_REQUEST.ToString(),
                    new SessionEvent(
                        Guid.NewGuid(),
                        SessionEventType.SESSION_REQUEST,
                        stage,
                        operation.OperationId,
                        null
                    ));

                return await tcs.Task.WaitAsync(operation.Cancellation.Token);
            }
            finally
            {
                _inputs.TryRemove(key, out _);
            }
        }

        public void ProvideValue(ResponseSessionCommand command)
        {
            if (command.WorkerId != _identity.WorkerId)
            {
                return;
            }
            var key = CreateInputKey(command.OperationId, command.Type);

            if (!_inputs.TryRemove(key, out var tcs))
                return;

            tcs.TrySetResult(command.Value);
        }

        public async Task CancelAsync(StopSessionCommand command)
        {
            if (command.WorkerId != _identity.WorkerId)
            {
                return;
            }
            if (!_operations.TryGetValue(command.OperationId, out var operation))
            {
                return;
            }

            operation.Cancellation.Cancel();

            await DisposeClientAsync(operation);

            return;
        }

        private async Task RemoveAsync(Guid operationId)
        {
            if (!_operations.TryRemove(
                    operationId,
                    out var operation))
            {
                return;
            }

            await DisposeClientAsync(operation);

            operation.Cancellation.Dispose();

            RemoveInputs(operationId);
        }

        private async Task DisposeClientAsync(SessionOperation operation)
        {
            if (operation.Client is null)
                return;

            await operation.Client.DisposeAsync();

            operation.Client = null;
        }

        private void RemoveInputs(Guid operationId)
        {
            var prefix = operationId + ":";

            foreach (var pair in _inputs)
            {
                if (pair.Key.StartsWith(prefix))
                {
                    _inputs.TryRemove(
                        pair.Key,
                        out var tcs);

                    tcs?.TrySetCanceled();
                }
            }
        }

        private static string CreateInputKey(Guid operationId, string type)
        {
            return $"{operationId}:{type}";
        }

        public bool IsRunning(Guid operationId)
        {
            return _operations.ContainsKey(operationId);
        }

        public bool TryGetOperation(Guid operationId, out SessionOperation? operation)
        {
            return _operations.TryGetValue(
                operationId,
                out operation);
        }
    }
}