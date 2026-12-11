

using Npgsql;
using TelegramService.Setting;

namespace TelegramService;

class PostgreStore : Stream
{
    private readonly NpgsqlConnection _sql;
    private readonly string _sessionName;
    private readonly string _scheme;
    private readonly string _table;
    private readonly byte[] _data;
    private readonly int _dataLen;
    private readonly PostgreStoreOptions _options;

    public PostgreStore(PostgreStoreOptions options, string sessionName)
    {
        _options = options;
        _sessionName = sessionName;
        _scheme = options.Scheme;
        _table = options.TableSessions;
        _data = Array.Empty<byte>();
        _sql = new NpgsqlConnection($"User ID={options.User};Password={options.Password};Host={options.Host};" +
            $"Port={options.Port};Database={options.Database};Pooling=true;");
        _sql.Open();
        using var cmd = new NpgsqlCommand($"SELECT data FROM {_scheme}.{_table} WHERE phone = @phone", _sql);
        cmd.Parameters.AddWithValue("phone", _sessionName);
        using var rdr = cmd.ExecuteReader();
        if (rdr.Read())
        {
            _data = rdr[0] as byte[] ?? Array.Empty<byte>();
            _dataLen = _data.Length;
        }
    }

    protected override void Dispose(bool disposing)
    {
        _sql.Dispose();
    }

    public override int Read(byte[] buffer, int offset, int count)
    {
        Array.Copy(_data, 0, buffer, offset, count);
        return count;
    }

    public override void Write(byte[] buffer, int offset, int count)
    {
        using var cmd = new NpgsqlCommand(
            $"""
            INSERT INTO {_scheme}.{_table} (phone, data, created_at)
            VALUES (@phone, @data, now())
            ON CONFLICT (phone)
            DO UPDATE SET
                data = EXCLUDED.data,
                updated_at = now()
            """,
            _sql);

        cmd.Parameters.AddWithValue("phone", _sessionName);
        cmd.Parameters.AddWithValue("data", count == buffer.Length ? buffer : buffer[offset..(offset + count)]);
        cmd.ExecuteNonQuery();
    }

    public override long Length => _dataLen;
    public override long Position { get => 0; set { } }
    public override bool CanSeek => false;
    public override bool CanRead => true;
    public override bool CanWrite => true;
    public override long Seek(long offset, SeekOrigin origin) => 0;
    public override void SetLength(long value) { }
    public override void Flush() { }
}