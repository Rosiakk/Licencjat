import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import "./Goals.css";

const Goals = () => {
  const [goals, setGoals] = useState([]);
  const [budgets, setBudgets] = useState([]);
  const [token] = useState(localStorage.getItem("token"));
  const navigate = useNavigate();

  const [newGoal, setNewGoal] = useState({
    name: "",
    targetAmount: "",
    deadline: "",
  });

  const [selectedGoal, setSelectedGoal] = useState(null);
  const [fundAmount, setFundAmount] = useState("");
  const [selectedBudgetId, setSelectedBudgetId] = useState("");

  const fetchData = async () => {
    try {
      const [goalsRes, budgetsRes] = await Promise.all([
        axios.get("http://localhost:8080/api/goals", {
          headers: { Authorization: `Bearer ${token}` },
        }),
        axios.get("http://localhost:8080/api/budgets", {
          headers: { Authorization: `Bearer ${token}` },
        }),
      ]);
      setGoals(goalsRes.data);
      setBudgets(budgetsRes.data);
    } catch (error) {
      console.error("Błąd pobierania danych", error);
    }
  };

  useEffect(() => {
    // eslint-disable-next-line
    fetchData();
  }, []);

  const handleCreateGoal = async (e) => {
    e.preventDefault();
    try {
      await axios.post("http://localhost:8080/api/goals", newGoal, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setNewGoal({ name: "", targetAmount: "", deadline: "" });
      fetchData();
    } catch (error) {
      alert(error, "Błąd tworzenia celu");
    }
  };

  const handleAddFunds = async (e) => {
    e.preventDefault();
    if (!selectedBudgetId || !fundAmount) return;

    try {
      await axios.post(
        `http://localhost:8080/api/goals/${selectedGoal.id}/add-funds`,
        {
          amount: parseFloat(fundAmount),
          budgetId: parseInt(selectedBudgetId),
        },
        { headers: { Authorization: `Bearer ${token}` } },
      );

      setSelectedGoal(null);
      setFundAmount("");
      fetchData();
      alert("Pieniądze zostały przelane na cel!");
    } catch (error) {
      if (error.response && error.response.status === 400) {
        alert("Odmowa: Nie masz wystarczających środków w wybranym budżecie!");
      } else {
        alert("Błąd serwera podczas wpłaty.");
      }
    }
  };

  const handleDeleteGoal = async (id) => {
    if (window.confirm("Usunąć cel?")) {
      await axios.delete(`http://localhost:8080/api/goals/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      fetchData();
    }
  };

  return (
    <div className="goals-container">
      <div className="header-bar">
        <button className="back-btn" onClick={() => navigate("/home")}>
          ← Powrót
        </button>
        <h2>Twoje Cele Oszczędnościowe </h2>
      </div>

      <div className="add-goal-card">
        <h3>Dodaj nowy cel oszczędnościowy</h3>
        <form onSubmit={handleCreateGoal} className="goal-form">
          <input
            type="text"
            placeholder="Na co zbierasz?"
            value={newGoal.name}
            onChange={(e) => setNewGoal({ ...newGoal, name: e.target.value })}
            required
          />
          <input
            type="number"
            placeholder="Kwota docelowa"
            value={newGoal.targetAmount}
            onChange={(e) =>
              setNewGoal({ ...newGoal, targetAmount: e.target.value })
            }
            required
          />
          <input
            type="date"
            value={newGoal.deadline}
            onChange={(e) =>
              setNewGoal({ ...newGoal, deadline: e.target.value })
            }
            required
          />
          <button type="submit" className="save-btn">
            Stwórz cel
          </button>
        </form>
      </div>

      <div className="goals-grid">
        {goals.map((goal) => {
          const progress = Math.min(
            (goal.currentAmount / goal.targetAmount) * 100,
            100,
          ).toFixed(1);
          return (
            <div key={goal.id} className="goal-card">
              <button
                className="del-btn"
                onClick={() => handleDeleteGoal(goal.id)}
              >
                ✕
              </button>
              <h4>{goal.name}</h4>
              <div className="goal-amounts">
                <span>{goal.currentAmount.toFixed(2)} PLN</span>
                <span>z {goal.targetAmount.toFixed(2)} PLN</span>
              </div>

              <div className="progress-bar-bg">
                <div
                  className="progress-bar-fill"
                  style={{ width: `${progress}%` }}
                ></div>
              </div>
              <p className="progress-text">{progress}% celu osiągnięte</p>
              <p className="deadline-text">Termin: {goal.deadline}</p>

              <button
                className="fund-btn"
                onClick={() => setSelectedGoal(goal)}
              >
                Wpłać środki
              </button>
            </div>
          );
        })}
      </div>

      {selectedGoal && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h3>Wpłata na: {selectedGoal.name}</h3>
            <form onSubmit={handleAddFunds}>
              <label>Kwota wpłaty:</label>
              <input
                type="number"
                step="0.01"
                value={fundAmount}
                onChange={(e) => setFundAmount(e.target.value)}
                required
              />

              <label>Z którego budżetu zabrać?</label>
              <select
                value={selectedBudgetId}
                onChange={(e) => setSelectedBudgetId(e.target.value)}
                required
              >
                <option value="">Wybierz budżet...</option>
                {budgets.map((b) => (
                  <option key={b.id} value={b.id}>
                    {b.name} ({b.balance.toFixed(2)} PLN)
                  </option>
                ))}
              </select>

              <div className="modal-actions">
                <button type="submit" className="confirm-btn">
                  Potwierdź przelew
                </button>
                <button
                  type="button"
                  className="cancel-btn"
                  onClick={() => setSelectedGoal(null)}
                >
                  Anuluj
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Goals;
