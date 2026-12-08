import { inject } from "@angular/core";
import { CanDeactivateFn } from "@angular/router";
import { MatDialog } from "@angular/material/dialog";
import { Observable, of } from "rxjs";
import { ConfirmDialogComponent } from "../components/confirm-dialog/confirm-dialog";

export interface HasUnsavedChanges {
  hasUnsavedChanges(): boolean;
}

export function confirmDiscardChanges(
  dialog: MatDialog,
  component: HasUnsavedChanges,
): Observable<boolean> {
  if (!component.hasUnsavedChanges()) {
    return of(true);
  }
  return dialog
    .open(ConfirmDialogComponent, {
      data: {
        title: "Unsaved Changes",
        message: "You have unsaved changes. Are you sure you want to close?",
      },
    })
    .afterClosed();
}

export const unsavedChangesGuard: CanDeactivateFn<HasUnsavedChanges> = (
  component,
) => {
  return confirmDiscardChanges(inject(MatDialog), component);
};
