
function Dashboard() {
  return (
    <div className="min-h-screen bg-slate-100 flex">

      {/* Sidebar */}
      <aside className="w-64 bg-slate-900 text-white p-6">
        <h1 className="text-2xl font-bold text-blue-400">
          CampaignIQ
        </h1>

        <nav className="mt-10 space-y-4">
          <p className="text-blue-400 font-semibold">Dashboard</p>
          <p className="text-slate-300">Campaigns</p>
          <p className="text-slate-300">AI Assistant</p>
          <p className="text-slate-300">Settings</p>
        </nav>
      </aside>

      {/* Main Content */}
      <main className="flex-1 p-8">

        <h2 className="text-3xl font-bold text-slate-800">
          Dashboard
        </h2>

        <p className="text-slate-500 mt-2">
          Welcome to CampaignIQ Marketing Operations
        </p>

        {/* Statistics */}
        <div className="grid grid-cols-3 gap-6 mt-8">

          <div className="bg-white p-6 rounded-xl shadow-sm">
            <p className="text-slate-500">Total Campaigns</p>
            <h3 className="text-3xl font-bold mt-3">0</h3>
          </div>

          <div className="bg-white p-6 rounded-xl shadow-sm">
            <p className="text-slate-500">Active Campaigns</p>
            <h3 className="text-3xl font-bold text-green-600 mt-3">0</h3>
          </div>

          <div className="bg-white p-6 rounded-xl shadow-sm">
            <p className="text-slate-500">Total Budget</p>
            <h3 className="text-3xl font-bold text-blue-600 mt-3">₹0</h3>
          </div>

        </div>

      </main>
    </div>
  )
}

export default Dashboard
