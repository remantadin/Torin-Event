using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models
{
    public sealed record HandlerLease(
        long HandlerId
    );
}