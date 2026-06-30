import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from "recharts";
import "./Reports.css";

const formatMonthYear = (dateString) => {
  if (!dateString) return "";
  const [year, month] = dateString.split("-");
  const months = [
    "Styczeń",
    "Luty",
    "Marzec",
    "Kwiecień",
    "Maj",
    "Czerwiec",
    "Lipiec",
    "Sierpień",
    "Wrzesień",
    "Październik",
    "Listopad",
    "Grudzień",
  ];
  return `${months[parseInt(month, 10) - 1]} ${year}`;
};

const CustomTooltip = ({ active, payload, label }) => {
  if (active && payload && payload.length) {
    const total = payload[0].payload.totalExpense;
    return (
      <div className="custom-tooltip">
        <p className="label">{`${label}`}</p>
        <div
          style={{
            borderBottom: "1px solid #eee",
            paddingBottom: "5px",
            marginBottom: "5px",
          }}
        >
          <p style={{ margin: 0, fontWeight: "bold", color: "#2c3e50" }}>
            Suma całkowita: {total.toFixed(2)} PLN
          </p>
        </div>
        {payload.map((entry, index) => (
          <p
            key={index}
            style={{ color: entry.color, margin: 0, fontSize: "0.95rem" }}
          >
            {entry.dataKey}: {entry.value.toFixed(2)} PLN
          </p>
        ))}
      </div>
    );
  }
  return null;
};

const Reports = () => {
  const [reportData, setReportData] = useState([]);
  const [categoriesList, setCategoriesList] = useState([]);
  const [categoryColorsMap, setCategoryColorsMap] = useState({});
  const [token] = useState(localStorage.getItem("token"));
  const navigate = useNavigate();

  useEffect(() => {
    const fetchReport = async () => {
      try {
        const response = await axios.get(
          "http://localhost:8080/api/reports/monthly",
          {
            headers: { Authorization: `Bearer ${token}` },
          },
        );

        const uniqueCategories = new Set();
        const colorsMapping = {};

        const formattedData = response.data.map((item) => {
          const flatItem = {
            name: formatMonthYear(item.monthYear),
            totalExpense: item.totalExpense,
          };

          if (item.categoryBreakdown) {
            Object.keys(item.categoryBreakdown).forEach((catName) => {
              flatItem[catName] = item.categoryBreakdown[catName];
              uniqueCategories.add(catName);
            });
          }

          if (item.categoryColors) {
            Object.keys(item.categoryColors).forEach((catName) => {
              colorsMapping[catName] = item.categoryColors[catName];
            });
          }

          return flatItem;
        });

        setCategoriesList(Array.from(uniqueCategories));
        setCategoryColorsMap(colorsMapping);
        setReportData(formattedData);
      } catch (error) {
        console.error("Błąd pobierania raportu", error);
      }
    };

    fetchReport();
  }, [token]);

  return (
    <div className="reports-container">
      <div className="header-bar">
        <button className="back-btn" onClick={() => navigate("/home")}>
          ← Powrót do kokpitu
        </button>
        <h2>Raport Miesięczny 📊</h2>
      </div>

      <div className="report-content">
        <h3>Struktura wydatków</h3>
        {reportData.length > 0 ? (
          <div className="chart-wrapper">
            <ResponsiveContainer width="100%" height={400}>
              <BarChart
                data={reportData}
                margin={{ top: 20, right: 30, left: 20, bottom: 5 }}
              >
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis
                  dataKey="name"
                  tick={{ fill: "#2c3e50", fontWeight: "bold" }}
                />
                <YAxis tickFormatter={(value) => `${value} zł`} width={80} />
                <Tooltip
                  content={<CustomTooltip />}
                  cursor={{ fill: "transparent" }}
                />
                <Legend />

                {categoriesList.map((category) => (
                  <Bar
                    key={category}
                    dataKey={category}
                    stackId="a"
                    fill={categoryColorsMap[category] || "#bdc3c7"}
                    animationDuration={1500}
                    maxBarSize={80}
                  />
                ))}
              </BarChart>
            </ResponsiveContainer>
          </div>
        ) : (
          <div className="empty-report">
            <p>Brak danych do wygenerowania raportu.</p>
            <span>Dodaj pierwsze wydatki w swoich budżetach!</span>
          </div>
        )}
      </div>
    </div>
  );
};

export default Reports;
