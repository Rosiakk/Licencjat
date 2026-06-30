import { useState, useEffect } from "react";
import axios from "axios";
//import "/Users/daniel/Desktop/Studia/6semestr/Licencjat/apka/frontend/src/components/CategoryManager.css";
import "./CategoryManager.css";

const CategoryManager = ({ onCategoriesUpdated }) => {
  const [categories, setCategories] = useState([]);
  const [newCategoryName, setNewCategoryName] = useState("");
  const [newCategoryColor, setNewCategoryColor] = useState("#3498db");
  const [isOpen, setIsOpen] = useState(false);
  const token = localStorage.getItem("token");

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await axios.get(
          "http://localhost:8080/api/categories",
          {
            headers: { Authorization: `Bearer ${token}` },
          },
        );
        setCategories(response.data);
      } catch (error) {
        console.error("Błąd pobierania kategorii", error);
      }
    };
    fetchCategories();
  }, [token]);

  const handleAddCategory = async (e) => {
    e.preventDefault();
    if (!newCategoryName.trim()) return;

    try {
      const response = await axios.post(
        "http://localhost:8080/api/categories",
        { name: newCategoryName, color: newCategoryColor },
        { headers: { Authorization: `Bearer ${token}` } },
      );

      setCategories([...categories, response.data]);
      setNewCategoryName("");
      if (onCategoriesUpdated) {
        onCategoriesUpdated();
      }
    } catch (error) {
      console.error("Błąd dodawania kategorii", error);
    }
  };

  const handleDeleteCategory = async (id) => {
    if (window.confirm("Czy na pewno chcesz usunąć tę kategorię?")) {
      try {
        await axios.delete(`http://localhost:8080/api/categories/${id}`, {
          headers: { Authorization: `Bearer ${token}` },
        });
        setCategories(categories.filter((c) => c.id !== id));
      } catch (error) {
        if (error.response && error.response.status === 400) {
          alert("Odmowa: Masz podpiete wydatki do tej kategorii");
        } else {
          alert("Wystąpił błąd podczas usuwania kategorii.");
          console.error("Błąd usuwania kategorii", error);
        }
      }
    }
  };

  return (
    <div className="category-manager">
      <div className="category-header" onClick={() => setIsOpen(!isOpen)}>
        <h3>Zarządzaj kategoriami</h3>
        <span className="toggle-icon">{isOpen ? "▲ Zwiń" : "▼ Rozwiń"}</span>
      </div>

      {isOpen && (
        <div className="category-content">
          <form onSubmit={handleAddCategory} className="category-form">
            <input
              type="text"
              placeholder="Wpisz nową kategorię..."
              value={newCategoryName}
              onChange={(e) => setNewCategoryName(e.target.value)}
              required
            />
            <input
              type="color"
              value={newCategoryColor}
              onInput={(e) => setNewCategoryColor(e.target.value)}
              onChange={(e) => setNewCategoryColor(e.target.value)}
              title="Wybierz kolor kategorii"
              className="color-picker"
            />
            <button type="submit" className="add-cat-btn">
              Dodaj
            </button>
          </form>

          <ul className="category-list">
            {categories.length === 0 ? (
              <p className="empty-text">Brak kategorii. Dodaj pierwszą!</p>
            ) : (
              categories.map((category) => (
                <li key={category.id} className="category-item">
                  <span
                    className="category-badge"
                    style={{ color: category.color || "#95a5a6" }}
                  >
                    {category.name}
                  </span>
                  <button
                    onClick={() => handleDeleteCategory(category.id)}
                    className="del-cat-btn"
                  >
                    ✕
                  </button>
                </li>
              ))
            )}
          </ul>
        </div>
      )}
    </div>
  );
};

export default CategoryManager;
