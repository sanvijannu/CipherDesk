package cipherdesk.core;

import cipherdesk.exceptions.ToolException;

public abstract class BaseTool implements SecurityTool {
    private final String name;
    private final String description;
    private EventLogger logger;

    protected BaseTool(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void setLogger(EventLogger logger) {
        this.logger = logger;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getDescription() { return description; }

    @Override
    public final ToolResult run(ToolInput input) throws ToolException {
        try {
            validate(input);
            ToolResult result = execute(input);
            log(name + ": " + result.getMessage());
            return result;
        } catch (ToolException e) {
            log(name + " failed: " + e.getMessage());
            throw e;
        }
    }

    protected abstract void validate(ToolInput input) throws ToolException;

    protected abstract ToolResult execute(ToolInput input) throws ToolException;

    private void log(String event) {
        if (logger != null) {
            logger.log(event);
        }
    }
}