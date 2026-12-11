using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models.Events
{
    public sealed record WorkerHeartbeatEvent(
        Guid EventId,
        string WorkerId,
        IReadOnlyCollection<HandlerLease> Handlers,
        DateTimeOffset OccurredAt
    );
}