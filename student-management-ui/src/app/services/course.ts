import { Injectable, inject } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { BehaviorSubject, Observable, tap } from "rxjs";
import { Course } from "../models/course";

@Injectable({ providedIn: "root" })
export class CourseService {
  private http = inject(HttpClient);
  private apiUrl = "http://localhost:8080/api/courses";

  private coursesSubject = new BehaviorSubject<Course[]>([]);
  courses$ = this.coursesSubject.asObservable();

  loadCourses(): Observable<Course[]> {
    return this.http
      .get<Course[]>(this.apiUrl)
      .pipe(tap((courses) => this.coursesSubject.next(courses)));
  }

  createCourse(course: Course): Observable<Course> {
    return this.http
      .post<Course>(this.apiUrl, course)
      .pipe(tap(() => this.loadCourses().subscribe()));
  }

  updateCourse(id: number, course: Course): Observable<Course> {
    return this.http
      .put<Course>(`${this.apiUrl}/${id}`, course)
      .pipe(tap(() => this.loadCourses().subscribe()));
  }

  deleteCourse(id: number): Observable<void> {
    return this.http
      .delete<void>(`${this.apiUrl}/${id}`)
      .pipe(tap(() => this.loadCourses().subscribe()));
  }
}
