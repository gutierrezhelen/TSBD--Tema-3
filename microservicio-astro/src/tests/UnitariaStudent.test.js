// src/tests/UnitariaStudent.test.js
import studentService from "../services/studentService.js";

const { getStudents, createStudent, updateStudent, deleteStudent } = studentService;

global.fetch = jest.fn();

describe("Pruebas unitarias - StudentService", () => {
  beforeEach(() => {
    fetch.mockClear();
  });

  it("debe obtener la lista de estudiantes", async () => {
    fetch.mockResolvedValueOnce({
      json: () => Promise.resolve([{ id: 1, name: "Juan" }]),
    });

    const result = await getStudents();
    expect(result).toEqual([{ id: 1, name: "Juan" }]);
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/student");
  });

  it("debe crear un estudiante correctamente", async () => {
    const newStudent = { name: "Ana", age: 20 };
    fetch.mockResolvedValueOnce({
      json: () => Promise.resolve({ id: 2, ...newStudent }),
    });

    const result = await createStudent(newStudent);
    expect(result.name).toBe("Ana");
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/student", expect.objectContaining({
      method: "POST",
      body: JSON.stringify(newStudent),
      headers: { "Content-Type": "application/json" },
    }));
  });

  it("debe actualizar un estudiante correctamente", async () => {
    const updatedStudent = { name: "Ana María", age: 21 };
    fetch.mockResolvedValueOnce({
      json: () => Promise.resolve({ id: 2, ...updatedStudent }),
    });

    const result = await updateStudent(2, updatedStudent);
    expect(result.name).toBe("Ana María");
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/student/2", expect.objectContaining({
      method: "PUT",
      body: JSON.stringify(updatedStudent),
      headers: { "Content-Type": "application/json" },
    }));
  });

  it("debe eliminar un estudiante correctamente", async () => {
    fetch.mockResolvedValueOnce({});
    const result = await deleteStudent(2);
    expect(result).toBe(true);
    expect(fetch).toHaveBeenCalledWith("http://localhost:9090/api/student/2", { method: "DELETE" });
  });
});
