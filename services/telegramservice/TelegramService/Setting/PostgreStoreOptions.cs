using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace TelegramService.Setting
{
    public sealed class PostgreStoreOptions
    {
        public required string User { get; init; }
        public required string Password { get; init; }
        public required string Database { get; init; }
        public required string Host { get; init; }
        public required string Port { get; init; }
        public required string TableSessions { get; init; }
        public required string Scheme { get; init; }
    }
}