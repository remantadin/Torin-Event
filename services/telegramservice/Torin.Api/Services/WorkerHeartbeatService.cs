using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using Microsoft.Extensions.Options;
using Torin.Api.Infrastructure;
using Torin.Api.Models;
using Torin.Api.Models.Events;
using Torin.Api.Runtime;
using Torin.Api.Settings;

namespace Torin.Api.Services
{
    public sealed class WorkerHeartbeatService : BackgroundService
    {
        private readonly int FAILED_HB_MAX = 5;
        private readonly WorkerIdentity _identity;

        private readonly IConfiguration _configuration;

        private readonly IPublisher _publisher;

        private readonly IHandlerRuntimeManager _runtimeManager;

        private readonly string _topicForHb;

        private readonly WorkerOptions _workerOptions;

        private readonly ILogger<WorkerHeartbeatService> _logger;

        private readonly IHostApplicationLifetime _lifetime;

        public WorkerHeartbeatService(WorkerIdentity identity, IConfiguration configuration, IPublisher publisher,
            IHandlerRuntimeManager runtimeManager, IOptions<WorkerOptions> workerOptions, ILogger<WorkerHeartbeatService> logger,
            IHostApplicationLifetime lifetime)
        {
            _identity = identity;
            _configuration = configuration;
            _publisher = publisher;
            _runtimeManager = runtimeManager;
            _topicForHb = _configuration["kafka:HeartbeatTopic"] ?? "worker.events";
            _workerOptions = workerOptions.Value;
            _logger = logger;
            _lifetime = lifetime;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            var failedHeartbeat = 0;
            await RegisterWorker(stoppingToken);
            using var timer = new PeriodicTimer(TimeSpan.FromSeconds(15));

            while (await timer.WaitForNextTickAsync(stoppingToken))
            {
                try
                {
                    await PublishHeartbeat();
                    failedHeartbeat = 0;
                }
                catch (Exception ex)
                {
                    failedHeartbeat++;
                    _logger.LogWarning(ex,
                        "Failed to publish heartbeat. " +
                        "Missed {MissedHeartbeats} heartbeat(s).",
                        failedHeartbeat);

                    if (failedHeartbeat >= FAILED_HB_MAX)
                    {
                        await applicationClose();
                    }
                }
            }
        }

        private async Task applicationClose()
        {
            try
            {
                await _runtimeManager.StopLocallyAll()
                    .WaitAsync(TimeSpan.FromSeconds(10));
            }
            catch (Exception ex)
            {
                _logger.LogCritical(ex, "Failed to stop all handlers during shutdown.");
            }
            finally
            {
                _lifetime.StopApplication();
            }
        }

        private Task PublishHeartbeat()
        {
            var leases = _runtimeManager.GetLeases();

            var @event = new WorkerHeartbeatEvent(
                    Guid.NewGuid(),
                    _identity.WorkerId,
                    leases,
                    DateTimeOffset.UtcNow);

            return _publisher.PublishEventAsync(_topicForHb, @event.WorkerId,
            WorkerEventType.HEARTBEAT_WORKER.ToString(), @event);
        }

        private Task PublishWorkerRegistered()
        {
            var @event = new WorkerRegisteredEvent(
                    Guid.NewGuid(),
                    _identity.WorkerId,
                    _workerOptions.Hostname,
                    _workerOptions.Capacity,
                    DateTimeOffset.UtcNow);

            return _publisher.PublishEventAsync(_topicForHb, @event.WorkerId,
            WorkerEventType.REGISTERED_WORKER.ToString(), @event);
        }

        private async Task RegisterWorker(CancellationToken stoppingToken)
        {
            while (!stoppingToken.IsCancellationRequested)
            {
                try
                {
                    await PublishWorkerRegistered();
                    _logger.LogInformation("Worker {WorkerId} registered",_identity.WorkerId);
                    return;
                }
                catch (Exception ex)
                {
                    _logger.LogWarning(ex,
                        "Failed to register worker {WorkerId}. Retrying...", _identity.WorkerId);

                    await Task.Delay(TimeSpan.FromSeconds(3), stoppingToken);
                }
            }
        }
    }
}