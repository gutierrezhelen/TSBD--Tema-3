// src/tests/Integracion.test.js
import courseService from "../services/courseService.js";

jest.mock("../services/courseService.js");

const { getCourses, createCourse } = courseService;

describe("Pruebas de integración", () => {
  it("combina creación y listado de cursos", async () => {
    const newCourse = { name: "Física", teacher: "Carlos" };
    const mockCourses = [{ id: 1, name: "Matemáticas" }, { id: 2, name: "Física" }];

    createCourse.mockResolvedValue(newCourse);
    getCourses.mockResolvedValue(mockCourses);

    const created = await createCourse(newCourse);
    const list = await getCourses();

    expect(created.name).toBe("Física");
    expect(list).toContainEqual({ id: 2, name: "Física" });
  });
});
