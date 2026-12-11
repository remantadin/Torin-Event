using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models.Commands
{
    public sealed record StartSessionCommand(
        Guid CommandId,
        Guid OperationId,
        string ApiId,
        string Hash,
        string Phone,
        string WorkerId,
        bool WithQR
    );
}