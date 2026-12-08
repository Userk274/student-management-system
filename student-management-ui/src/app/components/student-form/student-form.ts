import { Component, OnInit, inject } from "@angular/core";
import { CommonModule } from "@angular/common";
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from "@angular/forms";
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogModule,
  MatDialogRef,
} from "@angular/material/dialog";
import { MatFormFieldModule } from "@angular/material/form-field";
import { MatInputModule } from "@angular/material/input";
import { MatButtonModule } from "@angular/material/button";
import { MatSelectModule } from "@angular/material/select";
import { MatIconModule } from "@angular/material/icon";
import { ErrorStateMatcher } from "@angular/material/core";
import { merge } from "rxjs";
import { filter } from "rxjs/operators";
import { Student } from "../../models/student";
import { Course } from "../../models/course";
import {
  HasUnsavedChanges,
  confirmDiscardChanges,
} from "../../guards/unsaved-changes-guard";

export class TouchedOrDirtyErrorStateMatcher implements ErrorStateMatcher {
  isErrorState(control: AbstractControl | null): boolean {
    return !!(control && control.invalid && (control.dirty || control.touched));
  }
}

function nonEmptyTrimmed(control: AbstractControl): ValidationErrors | null {
  const val = control.value;
  if (typeof val === "string" && val.trim().length === 0) {
    return { required: true };
  }
  return null;
}

function atLeastOneCourse(control: AbstractControl): ValidationErrors | null {
  const val = control.value;
  return Array.isArray(val) && val.length > 0 ? null : { required: true };
}

export interface StudentDialogData {
  student?: Student;
  allCourses: Course[];
}

export interface StudentDialogResult {
  student: Student;
  addedCourseIds: number[];
  removedCourseIds: number[];
}

@Component({
  selector: "app-student-form",
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: "./student-form.html",
  styleUrl: "./student-form.css",
})
export class StudentFormComponent implements OnInit, HasUnsavedChanges {
  private fb = inject(FormBuilder);
  private dialog = inject(MatDialog);
  private dialogRef = inject(MatDialogRef<StudentFormComponent>);
  readonly data = inject<StudentDialogData>(MAT_DIALOG_DATA);

  readonly isEditMode = !!this.data?.student?.id;
  readonly matcher = new TouchedOrDirtyErrorStateMatcher();
  private initialCourseIds = new Set<number>(
    (this.data?.student?.courses ?? []).map((c) => c.id!),
  );

  form = this.fb.group({
    firstName: [this.data?.student?.firstName ?? "", [Validators.required]],
    lastName: [this.data?.student?.lastName ?? "", [Validators.required]],
    email: [
      this.data?.student?.email ?? "",
      [Validators.required, Validators.email],
    ],
    courses: [
      (this.data?.student?.courses ?? []).map((c) => c.id!),
      [atLeastOneCourse],
    ],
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
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const selectedIds = new Set<number>(this.form.value.courses ?? []);
    const addedCourseIds = [...selectedIds].filter(
      (id) => !this.initialCourseIds.has(id),
    );
    const removedCourseIds = [...this.initialCourseIds].filter(
      (id) => !selectedIds.has(id),
    );

    const payload: Student = {
      id: this.data?.student?.id,
      firstName: this.form.value.firstName!.trim(),
      lastName: this.form.value.lastName!.trim(),
      email: this.form.value.email!.trim(),
      courses: this.data.allCourses.filter((c) => selectedIds.has(c.id!)),
    };

    this.dialogRef.close({
      student: payload,
      addedCourseIds,
      removedCourseIds,
    } as StudentDialogResult);
  }
}
