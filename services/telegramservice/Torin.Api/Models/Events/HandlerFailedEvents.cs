using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models.Events
{
    public sealed record HandlerFailedEvent(
        Guid EventId,
        Guid OperationId,
        long HandlerId,
        string WorkerId,
        string Error,
        DateTimeOffset OccurredAt
    );
}