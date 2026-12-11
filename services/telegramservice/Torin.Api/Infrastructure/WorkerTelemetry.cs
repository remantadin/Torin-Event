using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Infrastructure
{
    public static class WorkerTelemetry
    {
        public const string SourceName = "Torin.TelegramWorker";
        public static readonly ActivitySource ActivitySource = new(SourceName);
    }
}