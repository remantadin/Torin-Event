using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using Torin.Api.Models;

namespace Torin.Api.Models.Events
{
    public record SessionEvent(
        Guid EventId,
        SessionEventType Type,
        SessionStage? Stage,
        Guid OperationId,
        string? Message
    );
}