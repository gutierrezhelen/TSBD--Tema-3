import { fireEvent } from "@testing-library/dom";
import "@testing-library/jest-dom";

describe("Prueba de aceptación - Cursos", () => {
  beforeEach(() => {
    document.body.innerHTML = `
      <button id="addBtn">Agregar</button>
      <div id="modal" style="display:none;">Modal de prueba</div>
    `;

    const boton = document.getElementById("addBtn");
    const modal = document.getElementById("modal");

    boton.addEventListener("click", () => (modal.style.display = "block"));
  });

  it("muestra el modal al hacer clic en Agregar", () => {
    const boton = document.getElementById("addBtn");
    const modal = document.getElementById("modal");

    expect(modal).toHaveStyle("display: none");
    fireEvent.click(boton);
    expect(modal).toHaveStyle("display: block");
  });
});
