using System;
using System.Collections.Generic;
using System.ComponentModel.DataAnnotations;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Settings
{
    public sealed class WorkerOptions
    {
        public required string Id { get; init; }
        public required string Hostname { get; init; }

        public required int Capacity { get; init; }
    }
}