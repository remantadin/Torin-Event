using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;
using TelegramService;

namespace Torin.Api.Infrastructure
{
    public sealed class SessionOperation
    {
        public Guid OperationId { get; init; }

        public string WorkerId { get; init; } = null!;

        public string Phone { get; init; } = null!;

        public string ApiId { get; init; } = null!;

        public string Hash { get; init; } = null!;

        public bool WithQR { get; set; } = false;

        public ClientBase? Client { get; set; }

        public CancellationTokenSource Cancellation { get; init; } = null!;

        public DateTimeOffset ExpiresAt { get; init; }
    }
}