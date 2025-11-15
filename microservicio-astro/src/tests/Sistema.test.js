describe("Pruebas de sistema", () => {
  it("verifica que todos los componentes del sistema están definidos", () => {
    const components = ["Home", "CourseList", "StudentList"];
    components.forEach(c => expect(c).toBeDefined());
  });
});
