#!/usr/bin/env python3
"""
MCP Server for LanceDB Knowledge Base Search

Provides semantic search capabilities via Model Context Protocol.
Agents can use this to query the knowledge base.
"""

import sys
import os
import asyncio
from typing import Any, Sequence
import logging

# Add parent directory to path
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'scripts'))

from mcp.server.models import InitializationOptions
from mcp.server import NotificationOptions, Server
from mcp.server.stdio import stdio_server
from mcp.types import (
    Resource,
    Tool,
    TextContent,
    ImageContent,
    EmbeddedResource,
    LoggingLevel
)

# Import our search functions
try:
    from agent_search import search, get_context, search_multiple, list_services, get_stats
except ImportError:
    print("Error: Could not import agent_search. Make sure scripts/agent_search.py exists.", file=sys.stderr)
    sys.exit(1)

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("knowledge-search-mcp")

# Create server instance
server = Server("knowledge-search")


@server.list_tools()
async def handle_list_tools() -> list[Tool]:
    """List available tools for knowledge base search."""
    return [
        Tool(
            name="search_knowledge",
            description="""Search the knowledge base using semantic similarity.
            
Returns relevant documentation chunks based on natural language queries.
Use this to find information about system architecture, implementation details,
decisions, and troubleshooting guides.

Best for:
- Understanding system flows (payment, orders, inventory)
- Finding implementation details
- Researching architecture decisions
- Getting troubleshooting guidance

Example queries:
- "how does payment processing work"
- "order placement flow"
- "inventory management implementation"
""",
            inputSchema={
                "type": "object",
                "properties": {
                    "query": {
                        "type": "string",
                        "description": "Natural language search query (e.g., 'payment processing flow')"
                    },
                    "service": {
                        "type": "string",
                        "description": "Optional: Filter by service (architecture, implementation, decisions, references, troubleshooting, playbooks)",
                        "enum": ["architecture", "implementation", "decisions", "references", "troubleshooting", "playbooks", "systems"]
                    },
                    "limit": {
                        "type": "integer",
                        "description": "Maximum number of results to return (default: 5, max: 20)",
                        "default": 5,
                        "minimum": 1,
                        "maximum": 20
                    },
                    "min_similarity": {
                        "type": "number",
                        "description": "Minimum similarity threshold 0.0-1.0 (default: 0.0)",
                        "default": 0.0,
                        "minimum": 0.0,
                        "maximum": 1.0
                    }
                },
                "required": ["query"]
            }
        ),
        Tool(
            name="get_context",
            description="""Get formatted context from knowledge base for LLM consumption.

Returns a formatted string with relevant documentation chunks and citations,
optimized for including in LLM prompts. Automatically manages token limits
and provides source attribution.

Use this when you need:
- Context to answer user questions
- Background information for tasks
- Documentation to guide implementation
- Multiple related chunks combined

The output includes:
- Source file citations
- Formatted markdown content
- Automatic token limiting
""",
            inputSchema={
                "type": "object",
                "properties": {
                    "query": {
                        "type": "string",
                        "description": "Search query to find relevant context"
                    },
                    "max_tokens": {
                        "type": "integer",
                        "description": "Maximum tokens to return (default: 2000)",
                        "default": 2000,
                        "minimum": 100,
                        "maximum": 8000
                    },
                    "limit": {
                        "type": "integer",
                        "description": "Maximum number of chunks to search (default: 10)",
                        "default": 10,
                        "minimum": 1,
                        "maximum": 50
                    }
                },
                "required": ["query"]
            }
        ),
        Tool(
            name="search_multiple",
            description="""Search multiple topics and combine unique results.

Useful for comprehensive research across multiple related topics.
Automatically deduplicates results across queries.

Use this when you need:
- Information about several related topics
- Comprehensive understanding of a feature
- Cross-service documentation

Example:
- queries: ["payment processing", "order flow", "inventory management"]
- Returns unique results across all topics
""",
            inputSchema={
                "type": "object",
                "properties": {
                    "queries": {
                        "type": "array",
                        "items": {"type": "string"},
                        "description": "List of search queries",
                        "minItems": 1,
                        "maxItems": 10
                    },
                    "limit_per_query": {
                        "type": "integer",
                        "description": "Results per query (default: 3)",
                        "default": 3,
                        "minimum": 1,
                        "maximum": 10
                    }
                },
                "required": ["queries"]
            }
        ),
        Tool(
            name="list_services",
            description="""List all available services in the knowledge base.

Returns a list of service categories that can be used to filter searches.

Useful for:
- Discovering what documentation is available
- Planning filtered searches
- Understanding knowledge base structure
""",
            inputSchema={
                "type": "object",
                "properties": {}
            }
        ),
        Tool(
            name="get_stats",
            description="""Get statistics about the knowledge base.

Returns information about:
- Total number of chunks indexed
- Number of files indexed
- Distribution of chunks per service
- Average chunk size

Useful for:
- Checking knowledge base health
- Understanding coverage
- Debugging search issues
""",
            inputSchema={
                "type": "object",
                "properties": {}
            }
        )
    ]


@server.call_tool()
async def handle_call_tool(
    name: str,
    arguments: dict[str, Any] | None
) -> Sequence[TextContent | ImageContent | EmbeddedResource]:
    """Handle tool execution requests."""
    
    try:
        if name == "search_knowledge":
            # Extract parameters
            query = arguments.get("query", "")
            service = arguments.get("service")
            limit = arguments.get("limit", 5)
            min_similarity = arguments.get("min_similarity", 0.0)
            
            logger.info(f"Searching knowledge base: query='{query}', service={service}, limit={limit}")
            
            # Perform search
            results = search(
                query=query,
                service=service,
                limit=limit,
                min_similarity=min_similarity
            )
            
            # Format results
            if not results:
                return [TextContent(
                    type="text",
                    text="No results found. Try:\n- Broader search terms\n- Remove service filter\n- Lower min_similarity threshold"
                )]
            
            # Build response
            response_lines = [
                f"Found {len(results)} results for: '{query}'",
                ""
            ]
            
            if service:
                response_lines.append(f"Filtered by service: {service}")
                response_lines.append("")
            
            for i, result in enumerate(results, 1):
                response_lines.extend([
                    f"## Result {i}: {result['file_name']}",
                    f"**Service:** {result['service']}",
                    f"**Path:** {result['path']}",
                    f"**Similarity:** {result['similarity']:.2%}",
                    f"**Tokens:** ~{result['token_estimate']}",
                    "",
                    "**Content:**",
                    result['text'],
                    "",
                    "---",
                    ""
                ])
            
            return [TextContent(
                type="text",
                text="\n".join(response_lines)
            )]
        
        elif name == "get_context":
            # Extract parameters
            query = arguments.get("query", "")
            max_tokens = arguments.get("max_tokens", 2000)
            limit = arguments.get("limit", 10)
            
            logger.info(f"Getting context: query='{query}', max_tokens={max_tokens}, limit={limit}")
            
            # Get formatted context
            context = get_context(
                query=query,
                max_tokens=max_tokens,
                limit=limit
            )
            
            return [TextContent(
                type="text",
                text=context
            )]
        
        elif name == "search_multiple":
            # Extract parameters
            queries = arguments.get("queries", [])
            limit_per_query = arguments.get("limit_per_query", 3)
            
            logger.info(f"Searching multiple queries: {queries}")
            
            # Search multiple topics
            results = search_multiple(
                queries=queries,
                limit_per_query=limit_per_query
            )
            
            # Format results
            if not results:
                return [TextContent(
                    type="text",
                    text="No results found across any queries."
                )]
            
            response_lines = [
                f"Found {len(results)} unique results across {len(queries)} queries:",
                ""
            ]
            
            for i, result in enumerate(results, 1):
                response_lines.extend([
                    f"## Result {i}: {result['file_name']}",
                    f"**Service:** {result['service']}",
                    f"**Similarity:** {result['similarity']:.2%}",
                    "",
                    result['text'][:300] + ("..." if len(result['text']) > 300 else ""),
                    "",
                    "---",
                    ""
                ])
            
            return [TextContent(
                type="text",
                text="\n".join(response_lines)
            )]
        
        elif name == "list_services":
            logger.info("Listing available services")
            
            services = list_services()
            
            if not services:
                return [TextContent(
                    type="text",
                    text="No services found in knowledge base."
                )]
            
            response = [
                "# Available Services",
                "",
                "The knowledge base contains the following service categories:",
                ""
            ]
            
            for service in services:
                response.append(f"- **{service}**")
            
            response.extend([
                "",
                "Use these service names with the `service` parameter in search_knowledge to filter results."
            ])
            
            return [TextContent(
                type="text",
                text="\n".join(response)
            )]
        
        elif name == "get_stats":
            logger.info("Getting knowledge base statistics")
            
            stats = get_stats()
            
            if not stats or stats.get('total_chunks', 0) == 0:
                return [TextContent(
                    type="text",
                    text="Knowledge base statistics not available. Database may not be initialized."
                )]
            
            response = [
                "# Knowledge Base Statistics",
                "",
                f"**Total Chunks:** {stats.get('total_chunks', 'N/A'):,}",
                f"**Total Files:** {stats.get('total_files', 'N/A')}",
                f"**Average Chunk Size:** ~{stats.get('avg_chunk_tokens', 'N/A')} tokens",
                ""
            ]
            
            if stats.get('services'):
                response.append("## Chunks per Service:")
                response.append("")
                for service, count in sorted(stats['services'].items(), key=lambda x: x[1], reverse=True):
                    response.append(f"- **{service}:** {count:,} chunks")
            
            return [TextContent(
                type="text",
                text="\n".join(response)
            )]
        
        else:
            return [TextContent(
                type="text",
                text=f"Unknown tool: {name}"
            )]
    
    except Exception as e:
        logger.error(f"Error executing tool {name}: {e}", exc_info=True)
        return [TextContent(
            type="text",
            text=f"Error: {str(e)}"
        )]


async def main():
    """Run the MCP server."""
    logger.info("Starting Knowledge Search MCP Server")
    
    async with stdio_server() as (read_stream, write_stream):
        await server.run(
            read_stream,
            write_stream,
            InitializationOptions(
                server_name="knowledge-search",
                server_version="1.0.0",
                capabilities=server.get_capabilities(
                    notification_options=NotificationOptions(),
                    experimental_capabilities={},
                )
            )
        )


if __name__ == "__main__":
    asyncio.run(main())
