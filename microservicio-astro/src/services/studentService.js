// src/services/studentService.js
const BASE_URL = "http://localhost:9090/api/student";

async function getStudents() {
  try {
    const res = await fetch(BASE_URL);
    return await res.json();
  } catch (e) {
    console.error("Error al obtener estudiantes:", e);
    return [];
  }
}

async function createStudent(student) {
  try {
    const res = await fetch(BASE_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(student),
    });
    return await res.json();
  } catch (e) {
    console.error("Error al crear estudiante:", e);
    return null;
  }
}

async function updateStudent(id, student) {
  try {
    const res = await fetch(`${BASE_URL}/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(student),
    });
    return await res.json();
  } catch (e) {
    console.error("Error al actualizar estudiante:", e);
    return null;
  }
}

async function deleteStudent(id) {
  try {
    await fetch(`${BASE_URL}/${id}`, { method: "DELETE" });
    return true;
  } catch (e) {
    console.error("Error al eliminar estudiante:", e);
    return false;
  }
}

export default {
  getStudents,
  createStudent,
  updateStudent,
  deleteStudent,
};
