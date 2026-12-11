using System;
using System.Diagnostics;
using System.Text;
using System.Threading.Tasks;
using Confluent.Kafka;
using Newtonsoft.Json;
using OpenTelemetry;
using OpenTelemetry.Context.Propagation;
using Serilog;
using Torin.Api.Infrastructure;

namespace Torin.Api.Services
{
    public interface IPublisher
    {
        Task PublishAsync<T>(string topic, string key, T @event);
        Task PublishEventAsync<T>(string topic, string key, string type, T @event);
    }
    public class KafkaPublisher : IPublisher
    {
        private readonly IProducer<string, string> _producer;

        private static readonly TextMapPropagator Propagator = Propagators.DefaultTextMapPropagator;

        public KafkaPublisher(IConfiguration configuration)
        {
            var bootstrapServers = configuration["Kafka:BootstrapServers"] ?? "localhost:9092";
            var _producerConfig = new ProducerConfig()
            {
                BootstrapServers = bootstrapServers,
                Acks = Acks.All,
                EnableIdempotence = true,
                MessageSendMaxRetries = 10,
                RetryBackoffMs = 100
            };

            _producer = new ProducerBuilder<string, string>(_producerConfig)
            .SetErrorHandler((_, err) =>
            {
                Log.Error($"Producer error: {err}");
            }).Build();
        }

        public async Task PublishAsync<T>(string topic, string key, T @event)
        {
            var message = new Message<string, string>
            {
                Key = key,
                Value = JsonConvert.SerializeObject(@event)
            };

            await _producer.ProduceAsync(topic, message);
        }

        public async Task PublishEventAsync<T>(string topic, string key, string type, T @event)
        {
            using var activity = WorkerTelemetry.ActivitySource.StartActivity($"publish {topic}", ActivityKind.Producer);

            var headers = new Headers();

            var context = new PropagationContext(
                activity?.Context ?? Activity.Current?.Context ?? default,
                Baggage.Current);

            Propagator.Inject(
                context,
                headers,
                (carrier, headerName, headerValue) =>
                {
                    carrier.Add(
                        new Header(
                            headerName,
                            Encoding.UTF8.GetBytes(headerValue)));
                });

            var message = new Message<string, string>
            {
                Key = key,
                Value = JsonConvert.SerializeObject(new
                {
                    type,
                    payload = @event
                }),
                Headers = headers
            };

            await _producer.ProduceAsync(topic, message);
        }
    }
}