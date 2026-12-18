package gui.dialogs;

import gui.AppContext;
import gui.components.Form;
import gui.components.TextInput;
import people.Department;
import people.Validations;

import java.awt.BorderLayout;
import java.awt.Window;

/** Create or rename a department. */
public class DepartmentDialog extends BaseDialog {

    private final AppContext ctx;
    private final Department existing;
    private final TextInput name = new TextInput("e.g. Neurology", "hospital");
    private Department result;

    public DepartmentDialog(Window owner, AppContext ctx, Department existing) {
        super(owner,
                existing == null ? "New department" : "Rename department",
                existing == null ? "Departments group doctors by specialty" : existing.getId(),
                "hospital",
                existing == null ? "Create department" : "Save name");
        this.ctx = ctx;
        this.existing = existing;
        if (existing != null) {
            name.setText(existing.getName());
        }
        body.add(new Form(1).field("Department name", name), BorderLayout.CENTER);
    }

    @Override
    protected boolean onSubmit() {
        String n = name.getText().trim();
        if (!Validations.isValidName(n)) {
            name.setError(true);
            showError("Department names should contain letters and spaces only.");
            return false;
        }
        Department same = ctx.departments().searchDepartmentByName(n);
        if (same != null && same != existing) {
            name.setError(true);
            showError("A department called \"" + same.getName() + "\" already exists.");
            return false;
        }
        if (existing == null) {
            result = new Department(n);
            ctx.departments().addDepartment(result);
        } else {
            ctx.departments().editDepartmentName(existing.getId(), n);
            result = existing;
        }
        return true;
    }

    public Department result() {
        return result;
    }
}
