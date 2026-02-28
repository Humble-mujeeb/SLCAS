package controller;

import model.*;
import java.util.Stack;

/**
 * UndoManager implements the COMMAND PATTERN for undo functionality.
 * Every admin action (add, edit, delete item/user) is recorded as an Action object
 * and pushed onto a Stack.
 *
 * When the admin clicks "Undo Last Action", the most recent Action is popped
 * off the stack and reversed.
 *
 * Uses a STACK (LIFO - Last In, First Out) data structure:
 * the most recent action is always on top and undone first.
 */
public class UndoManager {

    /**
     * Inner class representing a single recorded admin action.
     * Stores everything needed to reverse that action.
     */
    private static class Action {
        String type;             // What happened: "ADD_ITEM", "DELETE_ITEM", "EDIT_ITEM", "DELETE_USER"
        LibraryItem item;        // The item involved (for item actions)
        model.UserAccount user;  // The user involved (for user actions)

        // For EDIT actions — store the OLD values so we can restore them
        String oldTitle;
        String oldAuthor;
        int    oldYear;
        String oldExtra; // genre / issue number / research field depending on item type

        /** Constructor for ADD_ITEM and DELETE_ITEM actions */
        Action(String type, LibraryItem item) {
            this.type = type;
            this.item = item;
        }

        /** Constructor for DELETE_USER actions */
        Action(String type, model.UserAccount user) {
            this.type = type;
            this.user = user;
        }

        /** Constructor for EDIT_ITEM actions — captures all old values before the edit */
        Action(String type, LibraryItem item,
               String oldTitle, String oldAuthor,
               int oldYear, String oldExtra) {
            this.type      = type;
            this.item      = item;
            this.oldTitle  = oldTitle;
            this.oldAuthor = oldAuthor;
            this.oldYear   = oldYear;
            this.oldExtra  = oldExtra;
        }
    }

    // The Stack that stores all recorded actions
    // Stack is LIFO — last action pushed is first to be undone
    private Stack<Action> undoStack = new Stack<>();

    // ==================== RECORD ACTIONS ====================
    // These methods are called every time an admin does something,
    // so we have a record ready if they want to undo it.

    /** Records that an item was just added (so undo = remove it) */
    public void recordAdd(LibraryItem item) {
        undoStack.push(new Action("ADD_ITEM", item));
    }

    /** Records that an item was just deleted (so undo = restore it) */
    public void recordDelete(LibraryItem item) {
        undoStack.push(new Action("DELETE_ITEM", item));
    }

    /**
     * Records that an item was just edited.
     * Saves all the OLD values before the edit so they can be restored.
     */
    public void recordEdit(LibraryItem item,
                           String oldTitle, String oldAuthor,
                           int oldYear, String oldExtra) {
        undoStack.push(new Action("EDIT_ITEM", item,
                oldTitle, oldAuthor, oldYear, oldExtra));
    }

    /** Records that a user was just deleted (so undo = restore them) */
    public void recordDeleteUser(model.UserAccount user) {
        undoStack.push(new Action("DELETE_USER", user));
    }

    // ==================== UNDO ====================

    /**
     * Undoes the most recent admin action.
     * Pops the top Action from the Stack and reverses it based on its type.
     *
     * @param database - needed to add/remove items and users
     * @return a message describing what was undone
     */
    public String undo(LibraryDatabase database) {
        // If nothing has been recorded, nothing to undo
        if (undoStack.isEmpty()) {
            return "Nothing to undo.";
        }

        // Pop the most recent action off the stack
        Action action = undoStack.pop();

        switch (action.type) {

            case "ADD_ITEM":
                // Undo an add = remove the item that was added
                // Use removeItemDirectly() to avoid double-recording on the undo stack
                database.removeItemDirectly(action.item.getItemId());
                return "Undid: Add of '" + action.item.getTitle() + "'";

            case "DELETE_ITEM":
                // Undo a delete = put the item back in the database
                database.addItem(action.item);
                return "Undid: Delete of '" + action.item.getTitle() + "'";

            case "DELETE_USER":
                // Undo a user delete = put the user back
                database.addUser(action.user);
                return "Undid: Delete of user '" + action.user.getName() + "'";

            case "EDIT_ITEM":
                // Undo an edit = restore all the old field values
                action.item.setTitle(action.oldTitle);
                action.item.setAuthor(action.oldAuthor);
                action.item.setYear(action.oldYear);
                applyOldExtra(action.item, action.oldExtra); // restore genre/issue/field
                return "Undid: Edit of '" + action.item.getTitle() + "'";
        }

        return "Nothing to undo.";
    }

    /** Returns true if there are actions available to undo */
    public boolean hasActions() {
        return !undoStack.isEmpty();
    }

    /** Returns the number of actions currently stored on the undo stack */
    public int size() {
        return undoStack.size();
    }

    /**
     * Helper method to restore the type-specific extra field of an item.
     * Book → genre, Magazine → issueNumber, Journal → researchField
     */
    private void applyOldExtra(LibraryItem item, String oldExtra) {
        if (item instanceof Book) {
            ((Book) item).setGenre(oldExtra);
        } else if (item instanceof Magazine) {
            try {
                ((Magazine) item).setIssueNumber(Integer.parseInt(oldExtra));
            } catch (NumberFormatException ignored) {}
        } else if (item instanceof Journal) {
            ((Journal) item).setResearchField(oldExtra);
        }
    }
}
