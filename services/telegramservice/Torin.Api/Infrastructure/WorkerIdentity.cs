using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Infrastructure
{
    public sealed class WorkerIdentity
    {
        public string WorkerId { get; }

        public WorkerIdentity(IConfiguration configuration)
        {
            WorkerId = configuration["Worker:Id"]
                ?? throw new InvalidOperationException(
                    "Worker:Id is not configured.");
        }
    }
}