# Testing with MCP Inspector

This guide explains how to test this project’s MCP server using **MCP Inspector**.

## Prerequisites

- Node.js 18+ installed
- `mcp-server` running on `http://localhost:8080`

Start server:

```bash
cd mcp-server
./mvnw spring-boot:run
```

## Launch MCP Inspector

Run Inspector with NPX:

```bash
npx @modelcontextprotocol/inspector
```

If prompted, install the package temporarily.

## Connect to this server

In Inspector UI:

1. Choose transport: **Streamable HTTP**
2. Set MCP URL: `http://localhost:8080/mcp`
3. Connect

After connecting, open the tools tab/list and verify tools are visible.

## Quick validation checklist

- Connection succeeds without errors
- At least one tool appears (for current config, e.g. `call_httpbin`)
- Running a tool returns a valid response payload

Example tool input for `call_httpbin`:

```json
{
  "query": "spring-ai"
}
```

## Common issue: Invalid Accept header

If you see:

`Invalid Accept header. Expected TEXT_EVENT_STREAM`

it usually means the request did not use Streamable HTTP/SSE semantics.

Use Inspector with **Streamable HTTP** transport (not plain browser navigation to `/mcp`).

## Optional low-level check with curl

SSE stream check:

```bash
curl -N -H "Accept: text/event-stream" http://localhost:8080/mcp
```

If this returns an open event stream, endpoint transport is working.
