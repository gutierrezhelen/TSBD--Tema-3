// src/tests/Rendimiento.test.js
import courseService from "../services/courseService.js";

const { getCourses } = courseService;

global.fetch = jest.fn(() =>
  Promise.resolve({
    json: () => Promise.resolve([{ id: 1, name: "Matemáticas" }])
  })
);

describe("Pruebas de rendimiento - CourseService", () => {
  beforeEach(() => {
    fetch.mockClear();
  });

  it("obtiene cursos rápidamente", async () => {
    const start = performance.now();
    const courses = await getCourses();
    const end = performance.now();

    expect(courses.length).toBeGreaterThan(0);
    expect(end - start).toBeLessThan(100); // ejemplo: menos de 100ms
  });
});
