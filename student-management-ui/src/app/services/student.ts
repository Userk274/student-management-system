import { Injectable, inject } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { BehaviorSubject, Observable, tap } from "rxjs";
import { Student } from "../models/student";

@Injectable({ providedIn: "root" })
export class StudentService {
  private http = inject(HttpClient);
  private apiUrl = "http://localhost:8080/api/students";

  private studentsSubject = new BehaviorSubject<Student[]>([]);
  students$ = this.studentsSubject.asObservable();

  loadStudents(): Observable<Student[]> {
    return this.http
      .get<Student[]>(this.apiUrl)
      .pipe(tap((students) => this.studentsSubject.next(students)));
  }

  createStudent(student: Student): Observable<Student> {
    return this.http
      .post<Student>(this.apiUrl, student)
      .pipe(tap(() => this.loadStudents().subscribe()));
  }

  updateStudent(id: number, student: Student): Observable<Student> {
    return this.http
      .put<Student>(`${this.apiUrl}/${id}`, student)
      .pipe(tap(() => this.loadStudents().subscribe()));
  }

  deleteStudent(id: number): Observable<void> {
    return this.http
      .delete<void>(`${this.apiUrl}/${id}`)
      .pipe(tap(() => this.loadStudents().subscribe()));
  }

  enrollCourse(studentId: number, courseId: number): Observable<Student> {
    return this.http
      .post<Student>(`${this.apiUrl}/${studentId}/courses/${courseId}`, {})
      .pipe(tap(() => this.loadStudents().subscribe()));
  }

  unenrollCourse(studentId: number, courseId: number): Observable<Student> {
    return this.http
      .delete<Student>(`${this.apiUrl}/${studentId}/courses/${courseId}`)
      .pipe(tap(() => this.loadStudents().subscribe()));
  }
}
