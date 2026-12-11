using System.Text.Json.Serialization;
using Newtonsoft.Json;

namespace DTOs.DTO
{
    public class AccessHashDTO
    {
        [JsonPropertyName("id_user")]
        public long IdUser { get; set; }
        [JsonPropertyName("id_group")]
        public long IdGroup { get; set; }
        [JsonPropertyName("hash")]
        public long Hash { get; set; }
    }
}