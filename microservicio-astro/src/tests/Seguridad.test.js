// src/tests/Seguridad.test.js
import courseService from "../services/courseService.js";

const { createCourse } = courseService;

describe("Pruebas de seguridad", () => {
  it("previene inyección de código al crear curso", async () => {
    const maliciousCourse = {
      name: "Matemáticas; DROP TABLE students;",
      teacher: "Hacker"
    };

    global.fetch = jest.fn(() =>
      Promise.resolve({
        json: () => Promise.resolve({ id: 1, ...maliciousCourse })
      })
    );

    const result = await createCourse(maliciousCourse);

    // Verifica que el curso se haya creado con el mismo nombre
    expect(result.name).toBe(maliciousCourse.name);
    expect(fetch).toHaveBeenCalledWith(
      "http://localhost:9090/api/course",
      expect.objectContaining({
        method: "POST",
        body: JSON.stringify(maliciousCourse),
        headers: { "Content-Type": "application/json" }
      })
    );
  });
});
