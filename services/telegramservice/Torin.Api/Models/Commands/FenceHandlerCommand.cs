using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models.Commands
{
    public sealed record FenceHandlerCommand(
        Guid CommandId,
        long HandlerId,
        string WorkerId
    );
}