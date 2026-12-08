import { Component, EventEmitter, Input, Output } from "@angular/core";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { MatTableModule } from "@angular/material/table";
import { MatButtonModule } from "@angular/material/button";
import { MatIconModule } from "@angular/material/icon";
import { Course } from "../../models/course";

@Component({
  selector: "app-course-list",
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: "./course-list.html",
  styleUrl: "./course-list.css",
})
export class CourseListComponent {
  @Input() courses: Course[] = [];
  @Output() add = new EventEmitter<void>();
  @Output() edit = new EventEmitter<Course>();
  @Output() delete = new EventEmitter<Course>();

  searchTerm = "";
  displayedColumns = ["code", "title", "description", "actions"];

  get filteredCourses(): Course[] {
    const term = this.searchTerm.trim().toLowerCase();
    if (!term) return this.courses;
    return this.courses.filter(
      (c) =>
        c.code.toLowerCase().includes(term) ||
        c.title.toLowerCase().includes(term) ||
        (c.description ?? "").toLowerCase().includes(term),
    );
  }
}
