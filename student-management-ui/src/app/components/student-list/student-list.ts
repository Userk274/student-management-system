import { Component, EventEmitter, Input, Output } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { MatTableModule } from "@angular/material/table";
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { Student } from "../../models/student";
import { Course } from "../../models/course";

@Component({
  selector: "app-student-list",
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: "./student-list.html",
  styleUrl: "./student-list.css",
})
export class StudentListComponent {
  @Input() students: Student[] = [];
  @Output() add = new EventEmitter<void>();
  @Output() edit = new EventEmitter<Student>();
  @Output() delete = new EventEmitter<Student>();
  @Output() removeCourse = new EventEmitter<{
    student: Student;
    course: Course;
  }>();

  searchTerm = "";
  displayedColumns = ["name", "email", "courses", "actions"];

  private readonly colors = [
    { bg: "#bbf7d0", text: "#14532d" }, // green
    { bg: "#fde68a", text: "#78350f" }, // yellow
    { bg: "#fecaca", text: "#7f1d1d" }, // coral
    { bg: "#bfdbfe", text: "#1e3a8a" }, // blue
    { bg: "#e9d5ff", text: "#581c87" }, // purple
  ];

  getBadgeStyle(id = 0) {
    const c = this.colors[id % this.colors.length];
    return { "background-color": c.bg, "border-color": c.bg, color: c.text };
  }

  get filteredStudents(): Student[] {
    const term = this.searchTerm.trim().toLowerCase();
    if (!term) return this.students;
    return this.students.filter(
      (s) =>
        `${s.firstName} ${s.lastName}`.toLowerCase().includes(term) ||
        s.email.toLowerCase().includes(term) ||
        (s.courses ?? []).some((c) => c.code.toLowerCase().includes(term)),
    );
  }
}
