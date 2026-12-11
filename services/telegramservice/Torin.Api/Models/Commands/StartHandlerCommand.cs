using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models.Commands
{
    public sealed record StartHandlerCommand(
        Guid CommandId,
        Guid OperationId,
        long HandlerId,
        string WorkerId
    );
}