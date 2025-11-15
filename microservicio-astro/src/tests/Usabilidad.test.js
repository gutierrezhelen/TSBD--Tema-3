import { fireEvent } from "@testing-library/dom";
import "@testing-library/jest-dom";

describe("Pruebas de usabilidad", () => {
  beforeEach(() => {
    document.body.innerHTML = `
      <input id="searchInput" placeholder="Buscar curso..." />
      <table><tbody id="courseTableBody"></tbody></table>
    `;
  });

  it("el campo de búsqueda existe y es accesible", () => {
    const search = document.getElementById("searchInput");
    expect(search).toBeInTheDocument();
    expect(search.placeholder).toBe("Buscar curso...");
  });

  it("permite escribir texto en el campo de búsqueda", () => {
    const search = document.getElementById("searchInput");
    fireEvent.input(search, { target: { value: "Matemáticas" } });
    expect(search.value).toBe("Matemáticas");
  });
});
