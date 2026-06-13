@echo off
REM Setup MCP Server for Knowledge Search

echo ========================================
echo Setup MCP Knowledge Search Server
echo ========================================
echo.

echo Step 1: Installing MCP dependencies...
pip install mcp

if errorlevel 1 (
    echo Error: Failed to install MCP dependencies
    pause
    exit /b 1
)

echo.
echo Step 2: Creating MCP configuration...

set CONFIG_DIR=%USERPROFILE%\.kiro\settings
set CONFIG_FILE=%CONFIG_DIR%\mcp.json
set PROJECT_PATH=%~dp0..\..\..\

REM Create directory if not exists
if not exist "%CONFIG_DIR%" mkdir "%CONFIG_DIR%"

REM Convert path for JSON (replace \ with /)
set JSON_PATH=%PROJECT_PATH:\=/%

REM Create config file
echo {> "%CONFIG_FILE%"
echo   "mcpServers": {>> "%CONFIG_FILE%"
echo     "knowledge-search": {>> "%CONFIG_FILE%"
echo       "command": "python",>> "%CONFIG_FILE%"
echo       "args": [>> "%CONFIG_FILE%"
echo         "%JSON_PATH%/mcp_server/knowledge_search_server.py">> "%CONFIG_FILE%"
echo       ],>> "%CONFIG_FILE%"
echo       "disabled": false,>> "%CONFIG_FILE%"
echo       "autoApprove": [>> "%CONFIG_FILE%"
echo         "search_knowledge",>> "%CONFIG_FILE%"
echo         "get_context",>> "%CONFIG_FILE%"
echo         "search_multiple",>> "%CONFIG_FILE%"
echo         "list_services",>> "%CONFIG_FILE%"
echo         "get_stats">> "%CONFIG_FILE%"
echo       ]>> "%CONFIG_FILE%"
echo     }>> "%CONFIG_FILE%"
echo   }>> "%CONFIG_FILE%"
echo }>> "%CONFIG_FILE%"

echo.
echo ========================================
echo Setup Complete!
echo ========================================
echo.
echo Configuration created at:
echo %CONFIG_FILE%
echo.
echo Next steps:
echo 1. Restart Kiro
echo 2. MCP server will connect automatically
echo 3. Try: "Search the knowledge base for payment processing"
echo.
echo Verify:
echo - Open Command Palette ^> MCP ^> View Connected Servers
echo - Should see "knowledge-search" server
echo.

pause
