import { Component, OnInit, inject } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogModule,
  MatDialogRef,
} from "@angular/material/dialog";
import { MatFormFieldModule } from "@angular/material/form-field";
import { MatInputModule } from "@angular/material/input";
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { merge } from "rxjs";
import { filter } from "rxjs/operators";
import { Course } from "../../models/course";
import {
  HasUnsavedChanges,
  confirmDiscardChanges,
} from "../../guards/unsaved-changes-guard";
import { TouchedOrDirtyErrorStateMatcher } from "../student-form/student-form";

@Component({
  selector: "app-course-form",
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: "./course-form.html",
  styleUrl: "./course-form.css",
})
export class CourseFormComponent implements OnInit, HasUnsavedChanges {
  private fb = inject(FormBuilder);
  private dialog = inject(MatDialog);
  private dialogRef = inject(MatDialogRef<CourseFormComponent>);
  readonly course = inject<Course | null>(MAT_DIALOG_DATA);

  readonly isEditMode = !!this.course?.id;
  readonly matcher = new TouchedOrDirtyErrorStateMatcher();

  form = this.fb.group({
    code: [this.course?.code ?? "", Validators.required],
    title: [this.course?.title ?? "", Validators.required],
    description: [this.course?.description ?? "", Validators.required],
  });

  ngOnInit(): void {
    this.dialogRef.disableClose = true;
    merge(
      this.dialogRef.backdropClick(),
      this.dialogRef.keydownEvents().pipe(filter((e) => e.key === "Escape")),
    ).subscribe(() => this.onCancel());
  }

  hasUnsavedChanges(): boolean {
    return this.form.dirty;
  }

  onCancel(): void {
    confirmDiscardChanges(this.dialog, this).subscribe((canClose) => {
      if (canClose) this.dialogRef.close();
    });
  }

  submit(): void {
    if (this.form.invalid) return;
    this.dialogRef.close({
      id: this.course?.id,
      code: this.form.value.code!,
      title: this.form.value.title!,
      description: this.form.value.description!,
    } as Course);
  }
}
