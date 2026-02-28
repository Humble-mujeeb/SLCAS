package controller;

import model.*;
import java.util.Stack;

public class UndoManager {

    // Each action is stored as a simple record of what happened
    private static class Action {
        String type;        // "ADD_ITEM", "DELETE_ITEM", "EDIT_ITEM"
        LibraryItem item;   // the item involved
        model.UserAccount user;
        // For edit — store old values to restore
        String oldTitle;
        String oldAuthor;
        int    oldYear;
        String oldExtra;

        // Constructor for ADD and DELETE
        Action(String type, LibraryItem item) {
            this.type = type;
            this.item = item;
        }
        Action(String type, model.UserAccount user) {
            this.type = type;
            this.user = user;
        }

        // Constructor for EDIT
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

    private Stack<Action> undoStack = new Stack<>();

    // ==================== RECORD ACTIONS ====================

    public void recordAdd(LibraryItem item) {
        undoStack.push(new Action("ADD_ITEM", item));
    }

    public void recordDelete(LibraryItem item) {
        undoStack.push(new Action("DELETE_ITEM", item));
    }

    public void recordEdit(LibraryItem item,
                           String oldTitle, String oldAuthor,
                           int oldYear, String oldExtra) {
        undoStack.push(new Action("EDIT_ITEM", item,
                oldTitle, oldAuthor, oldYear, oldExtra));
    }

    public void recordDeleteUser(model.UserAccount user) {
        undoStack.push(new Action("DELETE_USER", user));
    }

    // ==================== UNDO ====================

    public String undo(LibraryDatabase database) {
        if (undoStack.isEmpty()) {
            return "Nothing to undo.";
        }

        Action action = undoStack.pop();

        switch (action.type) {

            case "ADD_ITEM":
                // Undo add = remove the item that was added
                database.removeItemDirectly(action.item.getItemId());
                return "Undid: Add of '" + action.item.getTitle() + "'";

            case "DELETE_ITEM":
                // Undo delete = put it back
                database.addItem(action.item);
                return "Undid: Delete of '" + action.item.getTitle() + "'";

            case "DELETE_USER":
                database.addUser(action.user);
                return "Undid: Delete of user '" + action.user.getName() + "'";

            case "EDIT_ITEM":
                // Undo edit = restore old values
                action.item.setTitle(action.oldTitle);
                action.item.setAuthor(action.oldAuthor);
                action.item.setYear(action.oldYear);
                applyOldExtra(action.item, action.oldExtra);
                return "Undid: Edit of '" + action.item.getTitle() + "'";
        }

        return "Nothing to undo.";
    }

    public boolean hasActions() {
        return !undoStack.isEmpty();
    }

    public int size() {
        return undoStack.size();
    }

    // Helper to restore the extra field based on item type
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