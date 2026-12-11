using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Torin.Api.Models
{
    public enum SessionEventType
    {
        SESSION_FAILED,
        SESSION_CANCELED,
        SESSION_REQUEST,
        SESSION_QR_CODE,
        SESSION_SUCCESS
    }
}