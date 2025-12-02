package com.gomoku.command;

/**
 * Command interface for the Command pattern.
 * Encapsulates a user action as an object.
 */
public interface Command {
    /**
     * Executes the command.
     */
    void execute();
    
    /**
     * Gets the description of this command.
     * 
     * @return a description of what this command does
     */
    String getDescription();
}
