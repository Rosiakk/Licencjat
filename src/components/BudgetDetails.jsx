import { useState, useEffect, useCallback } from "react";
import { useParams, useLocation, useNavigate } from "react-router-dom";
import {
  PieChart,
  Pie,
  Cell,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from "recharts";
import CategoryManager from "../components/CategoryManager";
import axios from "axios";
import "./BudgetDetails.css";

const BudgetDetails = () => {
  const { id } = useParams();
  const location = useLocation();
  const navigate = useNavigate();

  const budget = location.state?.budget || { name: "Ładowanie...", balance: 0 };

  const [transactions, setTransactions] = useState([]);
  const [categories, setCategories] = useState([]);
  const [currentBalance, setCurrentBalance] = useState(budget.balance);

  const [newTransaction, setNewTransaction] = useState({
    title: "",
    amount: "",
    type: "EXPENSE",
    date: new Date().toISOString().split("T")[0],
    categoryId: "",
  });

  const token = localStorage.getItem("token");

  const fetchData = useCallback(async () => {
    try {
      const [transactionsRes, categoriesRes] = await Promise.all([
        axios.get(`http://localhost:8080/api/transactions/budget/${id}`, {
          headers: { Authorization: `Bearer ${token}` },
        }),
        axios.get("http://localhost:8080/api/categories", {
          headers: { Authorization: `Bearer ${token}` },
        }),
      ]);

      setTransactions(transactionsRes.data);
      setCategories(categoriesRes.data);
    } catch (error) {
      console.error("Błąd pobierania danych", error);
    }
  }, [id, token]);

  useEffect(() => {
    // eslint-disable-next-line
    fetchData();
  }, [fetchData]);

  const handleAddTransaction = async (e) => {
    e.preventDefault();
    if (!newTransaction.categoryId) {
      alert("Wybierz kategorię!");
      return;
    }

    try {
      const payload = {
        ...newTransaction,
        amount: parseFloat(newTransaction.amount),
        budgetId: parseInt(id),
      };

      const response = await axios.post(
        "http://localhost:8080/api/transactions",
        payload,
        { headers: { Authorization: `Bearer ${token}` } },
      );

      setTransactions([...transactions, response.data]);

      setCurrentBalance(
        (prevBalance) => prevBalance - parseFloat(newTransaction.amount),
      );

      setNewTransaction({ ...newTransaction, title: "", amount: "" });
    } catch (error) {
      console.error("Błąd dodawania transakcji", error);
    }
  };

  const handleDeleteTransaction = async (transactionId, amount) => {
    if (window.confirm("Usunąć tę transakcję?")) {
      try {
        await axios.delete(
          `http://localhost:8080/api/transactions/${transactionId}`,
          {
            headers: { Authorization: `Bearer ${token}` },
          },
        );

        setTransactions(transactions.filter((t) => t.id !== transactionId));

        setCurrentBalance(
          (prevBalance) => prevBalance + Math.abs(parseFloat(amount)),
        );
      } catch (error) {
        console.error("Błąd usuwania transakcji", error);
      }
    }
  };

  const expenses = transactions.filter((t) => t.type === "EXPENSE");
  const chartData = categories
    .map((category) => {
      const categoryTotal = expenses
        .filter((t) => String(t.categoryId) === String(category.id))
        .reduce((sum, t) => sum + Math.abs(t.amount), 0);
      return {
        name: category.name,
        value: categoryTotal,
        color: category.color || "#95a5a6",
      };
    })
    .filter((item) => item.value > 0);

  return (
    <div className="budget-details-container">
      <div className="header-bar">
        <button className="back-btn" onClick={() => navigate("/home")}>
          ← Wróć do kokpitu
        </button>
        <h2>{budget.name}</h2>
      </div>

      <div className="balance-banner">
        <h3>Dostępne środki:</h3>
        <p className={currentBalance >= 0 ? "positive" : "negative"}>
          {currentBalance.toFixed(2)} PLN
        </p>
      </div>
      <CategoryManager onCategoriesUpdated={fetchData} />
      <div className="content-layout">
        <div className="add-transaction-box">
          <h3>Dodaj wydatek</h3>
          <form onSubmit={handleAddTransaction}>
            <input
              type="text"
              placeholder="Na co wydałeś?"
              value={newTransaction.title}
              onChange={(e) =>
                setNewTransaction({ ...newTransaction, title: e.target.value })
              }
              required
            />
            <input
              type="number"
              step="0.01"
              placeholder="Kwota"
              value={newTransaction.amount}
              onChange={(e) =>
                setNewTransaction({ ...newTransaction, amount: e.target.value })
              }
              required
            />
            <input
              type="date"
              value={newTransaction.date}
              onChange={(e) =>
                setNewTransaction({ ...newTransaction, date: e.target.value })
              }
              required
            />
            <select
              value={newTransaction.categoryId}
              onChange={(e) =>
                setNewTransaction({
                  ...newTransaction,
                  categoryId: e.target.value,
                })
              }
              required
            >
              <option value="" disabled>
                Wybierz kategorię...
              </option>
              {categories.map((cat) => (
                <option key={cat.id} value={cat.id}>
                  {cat.name}
                </option>
              ))}
            </select>
            <button type="submit" className="save-btn">
              Dodaj wydatek
            </button>
          </form>
        </div>

        <div className="transactions-list-box">
          <h3>Historia transakcji</h3>
          {transactions.length === 0 ? (
            <p>Brak wydatków w tym budżecie.</p>
          ) : (
            <ul className="t-list">
              {transactions.map((t) => {
                const matchedCategory = categories.find(
                  (c) => c.id === t.categoryId,
                );

                const badgeColor = matchedCategory
                  ? matchedCategory.color
                  : "#95a5a6";

                return (
                  <li key={t.id} className="t-item">
                    <div className="t-info">
                      <strong>{t.title}</strong>

                      <span className="t-cat" style={{ color: badgeColor }}>
                        {t.categoryName || "Brak kategorii"}
                      </span>

                      <span className="t-date">{t.date}</span>
                    </div>
                    <div className="t-actions">
                      <span
                        className="t-amount"
                        style={{
                          color:
                            t.type === "EXPENSE" || t.amount < 0
                              ? "#e74c3c"
                              : "#2ecc71",
                        }}
                      >
                        {t.type === "EXPENSE" || t.amount < 0 ? "- " : "+ "}
                        {Math.abs(t.amount).toFixed(2)} PLN
                      </span>
                      <button
                        onClick={() => handleDeleteTransaction(t.id, t.amount)}
                        className="t-del-btn"
                      >
                        ✕
                      </button>
                    </div>
                  </li>
                );
              })}
            </ul>
          )}
        </div>
        <div className="chart-section">
          <h3>Struktura wydatków</h3>
          {chartData.length > 0 ? (
            <div style={{ width: "100%", height: 350 }}>
              <ResponsiveContainer>
                <PieChart>
                  <Pie
                    data={chartData}
                    dataKey="value"
                    nameKey="name"
                    cx="50%"
                    cy="50%"
                    outerRadius={110}
                    label={({ name, percent }) =>
                      `${name} ${(percent * 100).toFixed(0)}%`
                    }
                  >
                    {chartData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(value) => `${value.toFixed(2)} PLN`} />
                  <Legend verticalAlign="bottom" height={36} />
                </PieChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <p className="empty-chart-text">
              Dodaj pierwsze wydatki, aby zobaczyć wykres.
            </p>
          )}
        </div>
      </div>
    </div>
  );
};

export default BudgetDetails;
