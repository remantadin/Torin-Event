
using System.Text;
using Confluent.Kafka;
using OpenTelemetry;
using OpenTelemetry.Context.Propagation;

namespace Torin.Api.Infrastructure;

public static class TraceContextSerializer
{
    private static readonly TextMapPropagator Propagator = Propagators.DefaultTextMapPropagator;

    public static PropagationContext Extract(Headers? headers)
    {
        return Propagator.Extract(
            default,
            headers,
            (carrier, key) =>
            {
                if (carrier is null)
                    return Array.Empty<string>();

                var header = carrier.LastOrDefault(h => h.Key == key);

                if (header is null)
                    return Array.Empty<string>();

                return
                [
                    Encoding.UTF8.GetString(header.GetValueBytes())
                ];
            });
    }
}
