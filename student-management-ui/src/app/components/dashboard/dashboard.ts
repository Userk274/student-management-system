import { Component, OnInit, inject } from "@angular/core";
import { CommonModule } from "@angular/common";
import { MatIconModule } from "@angular/material/icon";
import { MatButtonModule } from "@angular/material/button";
import { MatDialog, MatDialogModule } from "@angular/material/dialog";
import { MatSnackBar, MatSnackBarModule } from "@angular/material/snack-bar";
import { forkJoin, of, switchMap } from "rxjs";
import { StudentService } from "../../services/student";
import { CourseService } from "../../services/course";
import { Student } from "../../models/student";
import { Course } from "../../models/course";
import { StudentListComponent } from "../student-list/student-list";
import { CourseListComponent } from "../course-list/course-list";
import {
  StudentFormComponent,
  StudentDialogResult,
} from "../student-form/student-form";
import { CourseFormComponent } from "../course-form/course-form";
import { ConfirmDialogComponent } from "../confirm-dialog/confirm-dialog";

@Component({
  selector: "app-dashboard",
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    MatButtonModule,
    MatDialogModule,
    MatSnackBarModule,
    StudentListComponent,
    CourseListComponent,
  ],
  templateUrl: "./dashboard.html",
  styleUrl: "./dashboard.css",
})
export class DashboardComponent implements OnInit {
  private studentService = inject(StudentService);
  private courseService = inject(CourseService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);

  students$ = this.studentService.students$;
  courses$ = this.courseService.courses$;
  activeTab: "students" | "courses" = "students";

  ngOnInit(): void {
    this.refreshData();
  }

  getTotalEnrollments(students: Student[]): number {
    return students.reduce((total, s) => total + (s.courses?.length ?? 0), 0);
  }

  openStudentPopup(student: Student | undefined, allCourses: Course[]): void {
    this.dialog
      .open(StudentFormComponent, { data: { student, allCourses } })
      .afterClosed()
      .subscribe((result?: StudentDialogResult) => {
        if (!result) return;

        const isEdit = !!result.student.id;
        const save$ = isEdit
          ? this.studentService.updateStudent(
              result.student.id!,
              result.student,
            )
          : this.studentService.createStudent(result.student);

        save$
          .pipe(
            switchMap((saved) => {
              const id = saved.id!;
              const syncCalls = [
                ...result.addedCourseIds.map((cId) =>
                  this.studentService.enrollCourse(id, cId),
                ),
                ...result.removedCourseIds.map((cId) =>
                  this.studentService.unenrollCourse(id, cId),
                ),
              ];
              return syncCalls.length ? forkJoin(syncCalls) : of(saved);
            }),
          )
          .subscribe(() => {
            this.studentService.loadStudents().subscribe();
            this.showMessage(isEdit ? "Student updated!" : "Student added!");
          });
      });
  }

  openCoursePopup(course?: Course): void {
    this.dialog
      .open(CourseFormComponent, { data: course ?? null })
      .afterClosed()
      .subscribe((savedCourse?: Course) => {
        if (!savedCourse) return;

        const isEdit = !!savedCourse.id;
        const save$ = isEdit
          ? this.courseService.updateCourse(savedCourse.id!, savedCourse)
          : this.courseService.createCourse(savedCourse);

        save$.subscribe(() => {
          this.refreshData();
          this.showMessage(isEdit ? "Course updated!" : "Course added!");
        });
      });
  }

  handleRemoveCourse(event: { student: Student; course: Course }): void {
    if (!event.student.id || !event.course.id) return;
    this.studentService
      .unenrollCourse(event.student.id, event.course.id)
      .subscribe(() => {
        this.studentService.loadStudents().subscribe();
        this.showMessage(`Removed ${event.course.code}.`);
      });
  }

  handleDeleteStudent(student: Student): void {
    this.confirm(
      "Delete Student",
      `Delete ${student.firstName} ${student.lastName}?`,
      () => {
        if (!student.id) return;
        this.studentService
          .deleteStudent(student.id)
          .subscribe(() => this.showMessage("Student deleted."));
      },
    );
  }

  handleDeleteCourse(course: Course): void {
    this.confirm(
      "Delete Course",
      `Delete ${course.code} (${course.title})?`,
      () => {
        if (!course.id) return;
        this.courseService.deleteCourse(course.id).subscribe(() => {
          this.refreshData();
          this.showMessage("Course deleted.");
        });
      },
    );
  }

  private confirm(title: string, message: string, onConfirm: () => void): void {
    this.dialog
      .open(ConfirmDialogComponent, { data: { title, message } })
      .afterClosed()
      .subscribe((ok) => {
        if (ok) onConfirm();
      });
  }

  private refreshData(): void {
    this.studentService.loadStudents().subscribe();
    this.courseService.loadCourses().subscribe();
  }

  private showMessage(msg: string): void {
    this.snackBar.open(msg, "Close", { duration: 3000 });
  }
}
