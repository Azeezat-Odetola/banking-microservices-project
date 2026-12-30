
import { useEffect, useState } from "react";
import {
  LayoutDashboard,
  ArrowLeftRight,
  Wallet,
  Bell,
  Settings,
  Search,
  Plus,
  ArrowUpRight,
  ArrowDownLeft,
  Eye,
  EyeOff,
  Menu,
  X,
  LogOut,
  Download,
  Send,
  MoreHorizontal,
} from "lucide-react";

import accountApi from "./services/accountApi";
import "./App.css";

const transactions = [
  {
    id: 1,
    name: "Salary Payment",
    description: "Monthly salary",
    type: "Deposit",
    date: "Dec 30, 2026",
    amount: "+₦250,000.00",
    status: "Successful",
  },
  {
    id: 2,
    name: "Online Purchase",
    description: "Shopping payment",
    type: "Withdrawal",
    date: "Dec 29, 2026",
    amount: "-₦15,000.00",
    status: "Successful",
  },
  {
    id: 3,
    name: "Transfer Received",
    description: "From another account",
    type: "Deposit",
    date: "Dec 28, 2026",
    amount: "+₦50,000.00",
    status: "Successful",
  },
  {
    id: 4,
    name: "Electricity Bill",
    description: "Utility payment",
    type: "Withdrawal",
    date: "Dec 27, 2026",
    amount: "-₦8,500.00",
    status: "Successful",
  },
];

function App() {
  const [activePage, setActivePage] = useState("Overview");
  const [showBalance, setShowBalance] = useState(true);
  const [mobileMenu, setMobileMenu] = useState(false);

  const [accounts, setAccounts] = useState([]);
  const [loadingAccounts, setLoadingAccounts] = useState(true);
  const [accountError, setAccountError] = useState("");

  // Temporary customer ID until authentication is connected.
  const customerId = 1;

  useEffect(() => {
    const fetchAccounts = async () => {
      try {
        setLoadingAccounts(true);
        setAccountError("");

        const response = await accountApi.get(
          `/customer/${customerId}`
        );

     const accountData = response.data;

     setAccounts(
       Array.isArray(accountData)
         ? accountData
         : accountData.value || []
     );
      } catch (error) {
        console.error("Error fetching accounts:", error);
        setAccountError(
          "Unable to load your account details. Please try again."
        );
      } finally {
        setLoadingAccounts(false);
      }
    };

    fetchAccounts();
  }, []);

  const totalBalance = accounts.reduce(
    (total, account) => total + Number(account.accountBalance || 0),
    0
  );

  const formatCurrency = (amount) =>
    new Intl.NumberFormat("en-NG", {
      style: "currency",
      currency: "NGN",
      minimumFractionDigits: 2,
    }).format(amount);

  const primaryAccount = accounts[0];

  const navigation = [
    { name: "Overview", icon: LayoutDashboard },
    { name: "Transactions", icon: ArrowLeftRight },
    { name: "Accounts", icon: Wallet },
    { name: "Notifications", icon: Bell },
    { name: "Settings", icon: Settings },
  ];

  const selectPage = (page) => {
    setActivePage(page);
    setMobileMenu(false);
  };

  return (
    <div className="app-container">
      {mobileMenu && (
        <div
          className="mobile-overlay"
          onClick={() => setMobileMenu(false)}
        />
      )}

      <aside className={`sidebar ${mobileMenu ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-icon">
            <Wallet size={23} />
          </div>

          <span>
            Zee<span className="brand-light">Bank</span>
          </span>

          <button
            className="mobile-close"
            onClick={() => setMobileMenu(false)}
          >
            <X size={20} />
          </button>
        </div>

        <div className="sidebar-label">MENU</div>

        <nav className="navigation">
          {navigation.map((item) => {
            const Icon = item.icon;

            return (
              <button
                key={item.name}
                className={`nav-item ${
                  activePage === item.name ? "active" : ""
                }`}
                onClick={() => selectPage(item.name)}
              >
                <Icon size={19} />
                <span>{item.name}</span>

                {item.name === "Notifications" && (
                  <span className="notification-count">3</span>
                )}
              </button>
            );
          })}
        </nav>

        <div className="sidebar-bottom">
          <div className="help-card">
            <div className="help-icon">?</div>
            <strong>Need help?</strong>
            <p>Our support team is here for you.</p>
            <button>Contact support</button>
          </div>

          <button className="nav-item logout">
            <LogOut size={19} />
            <span>Log out</span>
          </button>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="mobile-menu-button"
              onClick={() => setMobileMenu(true)}
            >
              <Menu size={23} />
            </button>

            <div>
              <h1>{activePage}</h1>
              <p className="breadcrumb">Home / {activePage}</p>
            </div>
          </div>

          <div className="topbar-right">
            <div className="search-box">
              <Search size={17} />
              <input placeholder="Search anything..." />
              <span>⌘ K</span>
            </div>

            <button className="top-icon notification-button">
              <Bell size={20} />
              <span />
            </button>

            <div className="profile">
              <div className="avatar">AO</div>

              <div className="profile-details">
                <strong>
                  {primaryAccount?.accountName || "Account Holder"}
                </strong>
                <span>
                  {primaryAccount?.accountType || "Personal Account"}
                </span>
              </div>
            </div>
          </div>
        </header>

        {activePage === "Overview" && (
          <div className="page-content">
            <section className="welcome-section">
              <div>
                <h2>Welcome back! 👋</h2>
                <p>
                  Here's what's happening with your account today.
                </p>
              </div>

              <button className="date-button">
                December 30, 2026
              </button>
            </section>

            {accountError && (
              <div className="account-error">
                {accountError}
                <button
                  onClick={() => window.location.reload()}
                >
                  Retry
                </button>
              </div>
            )}

            <section className="overview-grid">
              <div className="balance-card">
                <div className="card-top">
                  <span>Total account balance</span>

                  <button
                    className="eye-button"
                    onClick={() => setShowBalance(!showBalance)}
                  >
                    {showBalance ? (
                      <Eye size={19} />
                    ) : (
                      <EyeOff size={19} />
                    )}
                  </button>
                </div>

                <h2>
                  {loadingAccounts
                    ? "Loading..."
                    : showBalance
                      ? formatCurrency(totalBalance)
                      : "••••••••"}
                </h2>

                <div className="balance-footer">
                  <span>
                    {primaryAccount
                      ? `${primaryAccount.currency} · ${primaryAccount.accountNumber}`
                      : "NGN · Nigerian Naira"}
                  </span>

                  <span className="balance-status">
                    <span />
                    {primaryAccount?.status || "Account"}
                  </span>
                </div>

                <div className="balance-decoration decoration-one" />
                <div className="balance-decoration decoration-two" />
              </div>

              <div className="stat-card">
                <div className="stat-header">
                  <span>Total income</span>

                  <div className="stat-icon income-icon">
                    <ArrowDownLeft size={20} />
                  </div>
                </div>

                <h2>₦250,000.00</h2>
                <p className="stat-caption">Demo display</p>
              </div>

              <div className="stat-card">
                <div className="stat-header">
                  <span>Total expenses</span>

                  <div className="stat-icon expense-icon">
                    <ArrowUpRight size={20} />
                  </div>
                </div>

                <h2>₦23,500.00</h2>
                <p className="stat-caption">Demo display</p>
              </div>
            </section>

            {primaryAccount && (
              <section className="transactions-section">
                <div className="section-heading">
                  <div>
                    <h3>Account information</h3>
                    <p>Your connected bank account details.</p>
                  </div>
                </div>

                <div className="account-information">
                  <p>
                    <strong>Account name:</strong>{" "}
                    {primaryAccount.accountName}
                  </p>
                  <p>
                    <strong>Account number:</strong>{" "}
                    {primaryAccount.accountNumber}
                  </p>
                  <p>
                    <strong>Account type:</strong>{" "}
                    {primaryAccount.accountType}
                  </p>
                  <p>
                    <strong>Status:</strong>{" "}
                    {primaryAccount.status}
                  </p>
                </div>
              </section>
            )}

            <section className="quick-actions-section">
              <div className="section-heading">
                <div>
                  <h3>Quick actions</h3>
                  <p>Manage your money with ease.</p>
                </div>
              </div>

              <div className="quick-actions">
                <button className="action-card">
                  <div className="action-icon purple">
                    <Plus size={22} />
                  </div>
                  <span>Deposit</span>
                </button>

                <button className="action-card">
                  <div className="action-icon orange">
                    <ArrowUpRight size={22} />
                  </div>
                  <span>Withdraw</span>
                </button>

                <button className="action-card">
                  <div className="action-icon green">
                    <Send size={22} />
                  </div>
                  <span>Transfer</span>
                </button>

                <button className="action-card">
                  <div className="action-icon blue">
                    <Download size={22} />
                  </div>
                  <span>Statements</span>
                </button>
              </div>
            </section>

            <section className="transactions-section">
              <div className="section-heading transaction-heading">
                <div>
                  <h3>Recent transactions</h3>
                  <p>
                    Keep track of your latest account activity.
                  </p>
                </div>

                <button
                  className="view-all"
                  onClick={() => selectPage("Transactions")}
                >
                  View all <ArrowUpRight size={16} />
                </button>
              </div>

              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>TRANSACTION</th>
                      <th>TYPE</th>
                      <th>DATE</th>
                      <th>AMOUNT</th>
                      <th>STATUS</th>
                      <th></th>
                    </tr>
                  </thead>

                  <tbody>
                    {transactions.map((transaction) => (
                      <tr key={transaction.id}>
                        <td>
                          <div className="transaction-name">
                            <div
                              className={`transaction-icon ${
                                transaction.type === "Deposit"
                                  ? "deposit-icon"
                                  : "withdraw-icon"
                              }`}
                            >
                              {transaction.type === "Deposit" ? (
                                <ArrowDownLeft size={18} />
                              ) : (
                                <ArrowUpRight size={18} />
                              )}
                            </div>

                            <div>
                              <strong>{transaction.name}</strong>
                              <span>{transaction.description}</span>
                            </div>
                          </div>
                        </td>

                        <td>{transaction.type}</td>
                        <td>{transaction.date}</td>

                        <td
                          className={
                            transaction.type === "Deposit"
                              ? "positive-amount"
                              : "negative-amount"
                          }
                        >
                          {transaction.amount}
                        </td>

                        <td>
                          <span className="status-pill">
                            {transaction.status}
                          </span>
                        </td>

                        <td>
                          <button className="more-button">
                            <MoreHorizontal size={19} />
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>

            <footer className="footer">
              <span>© 2026 ZeeBank. All rights reserved.</span>
              <span>Banking, made smarter.</span>
            </footer>
          </div>
        )}

        {activePage !== "Overview" && (
          <div className="placeholder-page">
            <div className="placeholder-icon">
              {activePage === "Transactions" && (
                <ArrowLeftRight size={30} />
              )}
              {activePage === "Accounts" && <Wallet size={30} />}
              {activePage === "Notifications" && (
                <Bell size={30} />
              )}
              {activePage === "Settings" && (
                <Settings size={30} />
              )}
            </div>

            <h2>{activePage}</h2>

            <p>
              Your {activePage.toLowerCase()} page will be connected
              to the banking services next.
            </p>

            <button onClick={() => selectPage("Overview")}>
              Back to overview
            </button>
          </div>
        )}
      </main>
    </div>
  );
}

export default App;
