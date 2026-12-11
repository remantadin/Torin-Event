using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace Contracts.Infrastructure
{
    public enum Levels
    {
        INFO,
        WARNING,
        ERROR,
        FATAL_ERROR
    }

    public enum Command
    {
        START,
        STOP,
        RESTART
    }

    public class Log
    {
        public required string Message { get; set; } = string.Empty;
        public required DateTime LogDT { get; set; }
        public required Levels Level { get; set; } = Levels.INFO;
        public Command? Command { get; set; }
    }
}