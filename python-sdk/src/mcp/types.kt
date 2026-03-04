import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

const val LATEST_PROTOCOL_VERSION = "2024-11-05"

typealias ProgressToken = String
typealias Cursor = String
typealias RequestId = String
typealias AnyUrl = String
typealias FileUrl = String

@Serializable
data class RequestParams(
    val _meta: Meta? = null
) {
    @Serializable
    data class Meta(
        val progressToken: ProgressToken? = null
    )
}

@Serializable
data class NotificationParams(
    val _meta: Meta? = null
) {
    @Serializable
    data class Meta()
}

@Serializable
data class Request<out T : RequestParams>(
    val method: String,
    val params: T
)

@Serializable
data class PaginatedRequest<out T : RequestParams>(
    val cursor: Cursor? = null,
    method: String,
    params: T
) : Request<T>(method, params)

@Serializable
data class Notification<out T : NotificationParams>(
    val method: String,
    val params: T
)

@Serializable
data class Result(
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
)

@Serializable
data class PaginatedResult(
    val nextCursor: Cursor? = null,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class JSONRPCRequest(
    val jsonrpc: String = "2.0",
    val id: RequestId,
    val params: Map<String, JsonElement>? = null,
    method: String
) : Request<Map<String, JsonElement>>(method, params ?: emptyMap())

@Serializable
data class JSONRPCNotification(
    val jsonrpc: String = "2.0",
    val params: Map<String, JsonElement>? = null,
    method: String
) : Notification<Map<String, JsonElement>>(method, params ?: emptyMap())

@Serializable
data class JSONRPCResponse(
    val jsonrpc: String = "2.0",
    val id: RequestId,
    val result: Map<String, JsonElement>
)

@Serializable
data class ErrorData(
    val code: Int,
    val message: String,
    val data: JsonElement? = null
)

@Serializable
data class JSONRPCError(
    val jsonrpc: String = "2.0",
    val id: String,
    val error: ErrorData
)

@Serializable
data class JSONRPCMessage(
    val value: JsonElement
)

@Serializable
data class EmptyResult(
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class Implementation(
    val name: String,
    val version: String
)

@Serializable
data class RootsCapability(
    val listChanged: Boolean? = null
)

@Serializable
data class SamplingCapability()

@Serializable
data class ClientCapabilities(
    val experimental: Map<String, Map<String, JsonElement>>? = null,
    val sampling: SamplingCapability? = null,
    val roots: RootsCapability? = null
)

@Serializable
data class PromptsCapability(
    val listChanged: Boolean? = null
)

@Serializable
data class ResourcesCapability(
    val subscribe: Boolean? = null,
    val listChanged: Boolean? = null
)

@Serializable
data class ToolsCapability(
    val listChanged: Boolean? = null
)

@Serializable
data class LoggingCapability()

@Serializable
data class ServerCapabilities(
    val experimental: Map<String, Map<String, JsonElement>>? = null,
    val logging: LoggingCapability? = null,
    val prompts: PromptsCapability? = null,
    val resources: ResourcesCapability? = null,
    val tools: ToolsCapability? = null
)

@Serializable
data class InitializeRequestParams(
    val protocolVersion: String,
    val capabilities: ClientCapabilities,
    val clientInfo: Implementation
) : RequestParams()

@Serializable
data class InitializeRequest(
    val method: String = "initialize",
    val params: InitializeRequestParams
) : Request<InitializeRequestParams>(method, params)

@Serializable
data class InitializeResult(
    val protocolVersion: String,
    val capabilities: ServerCapabilities,
    val serverInfo: Implementation
) : Result()

@Serializable
data class InitializedNotification(
    val method: String = "notifications/initialized",
    val params: NotificationParams? = null
) : Notification<NotificationParams>(method, params ?: NotificationParams())

@Serializable
data class PingRequest(
    val method: String = "ping",
    val params: RequestParams? = null
) : Request<RequestParams>(method, params ?: RequestParams())

@Serializable
data class ProgressNotificationParams(
    val progressToken: ProgressToken,
    val progress: Float,
    val total: Float? = null
) : NotificationParams()

@Serializable
data class ProgressNotification(
    val method: String = "notifications/progress",
    val params: ProgressNotificationParams
) : Notification<ProgressNotificationParams>(method, params)

@Serializable
data class ListResourcesRequest(
    val method: String = "resources/list",
    val params: RequestParams? = null
) : PaginatedRequest<RequestParams>(method, params ?: RequestParams())

@Serializable
data class Resource(
    val uri: AnyUrl,
    val name: String,
    val description: String? = null,
    val mimeType: String? = null
)

@Serializable
data class ResourceTemplate(
    val uriTemplate: String,
    val name: String,
    val description: String? = null,
    val mimeType: String? = null
)

@Serializable
data class ListResourcesResult(
    val resources: List<Resource>,
    val nextCursor: Cursor? = null,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : PaginatedResult(nextCursor, meta)

@Serializable
data class ListResourceTemplatesRequest(
    val method: String = "resources/templates/list",
    val params: RequestParams? = null
) : PaginatedRequest<RequestParams>(method, params ?: RequestParams())

@Serializable
data class ListResourceTemplatesResult(
    val resourceTemplates: List<ResourceTemplate>,
    val nextCursor: Cursor? = null,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : PaginatedResult(nextCursor, meta)

@Serializable
data class ReadResourceRequestParams(
    val uri: AnyUrl
) : RequestParams()

@Serializable
data class ReadResourceRequest(
    val method: String = "resources/read",
    val params: ReadResourceRequestParams
) : Request<ReadResourceRequestParams>(method, params)

@Serializable
data class ResourceContents(
    val uri: AnyUrl,
    val mimeType: String? = null
)

@Serializable
data class TextResourceContents(
    val text: String,
    uri: AnyUrl,
    mimeType: String? = null
) : ResourceContents(uri, mimeType)

@Serializable
data class BlobResourceContents(
    val blob: String,
    uri: AnyUrl,
    mimeType: String? = null
) : ResourceContents(uri, mimeType)

@Serializable
data class ReadResourceResult(
    val contents: List<ResourceContents>,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class ResourceListChangedNotification(
    val method: String = "notifications/resources/list_changed",
    val params: NotificationParams? = null
) : Notification<NotificationParams>(method, params ?: NotificationParams())

@Serializable
data class SubscribeRequestParams(
    val uri: AnyUrl
) : RequestParams()

@Serializable
data class SubscribeRequest(
    val method: String = "resources/subscribe",
    val params: SubscribeRequestParams
) : Request<SubscribeRequestParams>(method, params)

@Serializable
data class UnsubscribeRequestParams(
    val uri: AnyUrl
) : RequestParams()

@Serializable
data class UnsubscribeRequest(
    val method: String = "resources/unsubscribe",
    val params: UnsubscribeRequestParams
) : Request<UnsubscribeRequestParams>(method, params)

@Serializable
data class ResourceUpdatedNotificationParams(
    val uri: AnyUrl
) : NotificationParams()

@Serializable
data class ResourceUpdatedNotification(
    val method: String = "notifications/resources/updated",
    val params: ResourceUpdatedNotificationParams
) : Notification<ResourceUpdatedNotificationParams>(method, params)

@Serializable
data class ListPromptsRequest(
    val method: String = "prompts/list",
    val params: RequestParams? = null
) : PaginatedRequest<RequestParams>(method, params ?: RequestParams())

@Serializable
data class PromptArgument(
    val name: String,
    val description: String? = null,
    val required: Boolean? = null
)

@Serializable
data class Prompt(
    val name: String,
    val description: String? = null,
    val arguments: List<PromptArgument>? = null
)

@Serializable
data class ListPromptsResult(
    val prompts: List<Prompt>,
    val nextCursor: Cursor? = null,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : PaginatedResult(nextCursor, meta)

@Serializable
data class GetPromptRequestParams(
    val name: String,
    val arguments: Map<String, String>? = null
) : RequestParams()

@Serializable
data class GetPromptRequest(
    val method: String = "prompts/get",
    val params: GetPromptRequestParams
) : Request<GetPromptRequestParams>(method, params)

@Serializable
data class TextContent(
    val type: String = "text",
    val text: String
)

@Serializable
data class ImageContent(
    val type: String = "image",
    val data: String,
    val mimeType: String
)

typealias Role = String

@Serializable
data class SamplingMessage(
    val role: Role,
    val content: TextContent
)

@Serializable
data class EmbeddedResource(
    val type: String = "resource",
    val resource: TextResourceContents
)

@Serializable
data class PromptMessage(
    val role: Role,
    val content: TextContent
)

@Serializable
data class GetPromptResult(
    val description: String? = null,
    val messages: List<PromptMessage>,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class PromptListChangedNotification(
    val method: String = "notifications/prompts/list_changed",
    val params: NotificationParams? = null
) : Notification<NotificationParams>(method, params ?: NotificationParams())

@Serializable
data class ListToolsRequest(
    val method: String = "tools/list",
    val params: RequestParams? = null
) : PaginatedRequest<RequestParams>(method, params ?: RequestParams())

@Serializable
data class Tool(
    val name: String,
    val description: String? = null,
    val inputSchema: Map<String, JsonElement>
)

@Serializable
data class ListToolsResult(
    val tools: List<Tool>,
    val nextCursor: Cursor? = null,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : PaginatedResult(nextCursor, meta)

@Serializable
data class CallToolRequestParams(
    val name: String,
    val arguments: Map<String, JsonElement>? = null
) : RequestParams()

@Serializable
data class CallToolRequest(
    val method: String = "tools/call",
    val params: CallToolRequestParams
) : Request<CallToolRequestParams>(method, params)

@Serializable
data class CallToolResult(
    val content: List<TextContent>,
    val isError: Boolean = false,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class ToolListChangedNotification(
    val method: String = "notifications/tools/list_changed",
    val params: NotificationParams? = null
) : Notification<NotificationParams>(method, params ?: NotificationParams())

typealias LoggingLevel = String

@Serializable
data class SetLevelRequestParams(
    val level: LoggingLevel
) : RequestParams()

@Serializable
data class SetLevelRequest(
    val method: String = "logging/setLevel",
    val params: SetLevelRequestParams
) : Request<SetLevelRequestParams>(method, params)

@Serializable
data class LoggingMessageNotificationParams(
    val level: LoggingLevel,
    val logger: String? = null,
    val data: JsonElement
) : NotificationParams()

@Serializable
data class LoggingMessageNotification(
    val method: String = "notifications/message",
    val params: LoggingMessageNotificationParams
) : Notification<LoggingMessageNotificationParams>(method, params)

typealias IncludeContext = String

@Serializable
data class ModelHint(
    val name: String? = null
)

@Serializable
data class ModelPreferences(
    val hints: List<ModelHint>? = null,
    val costPriority: Float? = null,
    val speedPriority: Float? = null,
    val intelligencePriority: Float? = null
)

@Serializable
data class CreateMessageRequestParams(
    val messages: List<SamplingMessage>,
    val modelPreferences: ModelPreferences? = null,
    val systemPrompt: String? = null,
    val includeContext: IncludeContext? = null,
    val temperature: Float? = null,
    val maxTokens: Int,
    val stopSequences: List<String>? = null,
    val metadata: Map<String, JsonElement>? = null
) : RequestParams()

@Serializable
data class CreateMessageRequest(
    val method: String = "sampling/createMessage",
    val params: CreateMessageRequestParams
) : Request<CreateMessageRequestParams>(method, params)

typealias StopReason = String

@Serializable
data class CreateMessageResult(
    val role: Role,
    val content: TextContent,
    val model: String,
    val stopReason: StopReason? = null,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class ResourceReference(
    val type: String = "ref/resource",
    val uri: String
)

@Serializable
data class PromptReference(
    val type: String = "ref/prompt",
    val name: String
)

@Serializable
data class CompletionArgument(
    val name: String,
    val value: String
)

@Serializable
data class CompleteRequestParams(
    val ref: ResourceReference,
    val argument: CompletionArgument
) : RequestParams()

@Serializable
data class CompleteRequest(
    val method: String = "completion/complete",
    val params: CompleteRequestParams
) : Request<CompleteRequestParams>(method, params)

@Serializable
data class Completion(
    val values: List<String>,
    val total: Int? = null,
    val hasMore: Boolean? = null
)

@Serializable
data class CompleteResult(
    val completion: Completion,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class ListRootsRequest(
    val method: String = "roots/list",
    val params: RequestParams? = null
) : Request<RequestParams>(method, params ?: RequestParams())

@Serializable
data class Root(
    val uri: FileUrl,
    val name: String? = null
)

@Serializable
data class ListRootsResult(
    val roots: List<Root>,
    @SerialName("_meta") val meta: Map<String, JsonElement>? = null
) : Result(meta)

@Serializable
data class RootsListChangedNotification(
    val method: String = "notifications/roots/list_changed",
    val params: NotificationParams? = null
) : Notification<NotificationParams>(method, params ?: NotificationParams())

@Serializable
data class ClientRequest(
    val request: JsonElement
)

@Serializable
data class ClientNotification(
    val notification: JsonElement
)

@Serializable
data class ClientResult(
    val result: JsonElement
)

@Serializable
data class ServerRequest(
    val request: JsonElement
)

@Serializable
data class ServerNotification(
    val notification: JsonElement
)

@Serializable
data class ServerResult(
    val result: JsonElement
)