using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models.Events
{
    public sealed record HandlerStoppedEvent(
        Guid EventId,
        Guid OperationId,
        long HandlerId,
        string WorkerId,
        DateTimeOffset OccurredAt
    );
}