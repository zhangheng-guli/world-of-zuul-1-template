package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommandWordsTest
{
    private final CommandWords words = new CommandWords();

    @Test
    public void allGameCommandsAreValid()
    {
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("help"));
        assertTrue(words.isCommand("quit"));
        assertTrue(words.isCommand("back"));
        assertTrue(words.isCommand("look"));
        assertTrue(words.isCommand("take"));
        assertTrue(words.isCommand("drop"));
        assertTrue(words.isCommand("items"));
    }

    @Test
    public void otherWordsAreInvalid()
    {
        assertFalse(words.isCommand("fly"));
        assertFalse(words.isCommand(""));
        assertFalse(words.isCommand(null));
    }
}