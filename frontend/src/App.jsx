import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import RegistroCliente from './components/RegistroCliente';
import DashboardClientes from './components/DashboardClientes';
import './App.css';

function App() {
  return (
    <Router>
      <div className="App">
        <Routes>
          <Route path="/" element={<RegistroCliente />} />
          <Route path="/dashboard" element={<DashboardClientes />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;
