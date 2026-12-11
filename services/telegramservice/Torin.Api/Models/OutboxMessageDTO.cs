using System;
using System.Collections.Generic;
using System.Linq;
using System.Text.Json;
using System.Text.Json.Nodes;
using System.Threading.Tasks;

namespace Torin.Api.Models
{
    public sealed record OutboxMessageDTO(
        string AggregateId,
        string AggregateType,
        string Type,
        JsonNode Payload,
        DateTime CreatedAt
    );
}