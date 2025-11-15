// UnitariaCourse.test.js
import courseService from "../services/courseService.js";

const { getCourses, createCourse, updateCourse, deleteCourse } = courseService;

global.fetch = jest.fn();

describe("Pruebas unitarias - CourseService", () => {
  beforeEach(() => {
    fetch.mockClear();
  });

  it("debe obtener la lista de cursos", async () => {
    fetch.mockResolvedValueOnce({
      json: () => Promise.resolve([{ id: 1, name: "Matemáticas" }]),
    });

    const result = await getCourses();
    expect(result).toEqual([{ id: 1, name: "Matemáticas" }]);
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/course");
  });

  it("debe crear un curso correctamente", async () => {
    const newCourse = { name: "Historia", teacher: "Luis" };
    fetch.mockResolvedValueOnce({
      json: () => Promise.resolve({ id: 2, ...newCourse }),
    });

    const result = await createCourse(newCourse);
    expect(result.name).toBe("Historia");
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/course", expect.objectContaining({
      method: "POST",
      body: JSON.stringify(newCourse),
      headers: { "Content-Type": "application/json" },
    }));
  });

  it("debe actualizar un curso correctamente", async () => {
    const updatedCourse = { name: "Historia Avanzada" };
    fetch.mockResolvedValueOnce({
      json: () => Promise.resolve({ id: 2, ...updatedCourse }),
    });

    const result = await updateCourse(2, updatedCourse);
    expect(result.name).toBe("Historia Avanzada");
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/course/2", expect.objectContaining({
      method: "PUT",
      body: JSON.stringify(updatedCourse),
      headers: { "Content-Type": "application/json" },
    }));
  });

  it("debe eliminar un curso correctamente", async () => {
    fetch.mockResolvedValueOnce({});
    const result = await deleteCourse(2);
    expect(result).toBe(true);
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/course/2", { method: "DELETE" });
  });
});
