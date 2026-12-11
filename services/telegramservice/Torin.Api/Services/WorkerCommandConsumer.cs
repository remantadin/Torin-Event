using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Linq;
using System.Text;
using System.Text.Json;
using System.Threading.Tasks;
using Confluent.Kafka;
using OpenTelemetry;
using Torin.Api.Infrastructure;
using Torin.Api.Models;

namespace Torin.Api.Services
{
    public sealed class WorkerCommandConsumer : BackgroundService
    {
        private readonly IConfiguration _configuration;

        private readonly ICommandDispatcher _dispatcher;

        private readonly WorkerIdentity _identity;

        private readonly ILogger<WorkerCommandConsumer> _logger;

        public WorkerCommandConsumer(IConfiguration configuration, ICommandDispatcher dispatcher, WorkerIdentity identity,
            ILogger<WorkerCommandConsumer> logger)
        {
            _configuration = configuration;
            _dispatcher = dispatcher;
            _identity = identity;
            _logger = logger;
        }

        protected override async Task ExecuteAsync(CancellationToken stoppingToken)
        {
            var config = new ConsumerConfig
            {
                BootstrapServers = _configuration["Kafka:BootstrapServers"],

                GroupId = _configuration["Kafka:GroupId"] + _identity.WorkerId,

                AutoOffsetReset = AutoOffsetReset.Latest,

                EnableAutoCommit = false,

                EnableAutoOffsetStore = false
            };

            using var consumer = new ConsumerBuilder<string, string>(config).Build();

            consumer.Subscribe([_configuration["Kafka:CommandsHandlerTopic"], _configuration["Kafka:CommandsSessionTopic"]]);

            try
            {
                while (!stoppingToken.IsCancellationRequested)
                {
                    ConsumeResult<string, string> result;

                    try
                    {
                        result = consumer.Consume(stoppingToken);
                    }
                    catch (ConsumeException ex)
                    {
                        _logger.LogError(ex, "Kafka worker command consume error.");

                        continue;
                    }

                    try
                    {
                        var typeHeader = result.Message.Headers.FirstOrDefault(h => h.Key == "type");
                        var type = typeHeader == null ? null : Encoding.UTF8.GetString(typeHeader.GetValueBytes());
                        if (result.Message.Key == _identity.WorkerId && type is not null)
                        {
                            var parentContext = TraceContextSerializer.Extract(result.Message.Headers);

                            var previousBaggage = Baggage.Current;
                            Baggage.Current = parentContext.Baggage;

                            try
                            {
                                using var activity = WorkerTelemetry.ActivitySource.StartActivity(
                                        $"process {type}",
                                        ActivityKind.Consumer,
                                        parentContext.ActivityContext);

                                activity?.SetTag("messaging.system", "kafka");

                                activity?.SetTag("messaging.destination.name", result.Topic);

                                activity?.SetTag("messaging.operation.type", "process");

                                activity?.SetTag("messaging.message.key", result.Message.Key);

                                await _dispatcher.DispatchAsync(result.Message.Value, type, stoppingToken);
                            }
                            finally
                            {
                                Baggage.Current = previousBaggage;
                            }
                        }
                        consumer.Commit(result);
                    }
                    catch (Exception ex)
                    {
                        _logger.LogError(ex, "Failed to process worker command.");

                        await Task.Delay(TimeSpan.FromSeconds(1), stoppingToken);
                    }
                }
            }
            finally
            {
                consumer.Close();
            }
        }
    }
}