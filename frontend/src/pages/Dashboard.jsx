
import { useEffect, useState } from 'react'
import api from '../services/api'

function Dashboard() {
  const [dashboard, setDashboard] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const response = await api.get('/api/dashboard')
        setDashboard(response.data)
      } catch (err) {
        console.error('Dashboard API Error:', err)
        setError('Unable to load dashboard data.')
      } finally {
        setLoading(false)
      }
    }

    fetchDashboard()
  }, [])

  const stats = [
    {
      title: 'Total Campaigns',
      value: dashboard?.totalCampaigns,
      color: 'text-slate-800'
    },
    {
      title: 'Active Campaigns',
      value: dashboard?.activeCampaigns,
      color: 'text-green-600'
    },
    {
      title: 'Paused Campaigns',
      value: dashboard?.pausedCampaigns,
      color: 'text-yellow-600'
    },
    {
      title: 'Completed Campaigns',
      value: dashboard?.completedCampaigns,
      color: 'text-blue-600'
    },
    {
      title: 'Cancelled Campaigns',
      value: dashboard?.cancelledCampaigns,
      color: 'text-red-600'
    },
    {
      title: 'Total Budget',
      value: dashboard
        ? `₹${Number(dashboard.totalBudget ?? 0).toLocaleString('en-IN')}`
        : '₹0',
      color: 'text-blue-600'
    }
  ]

  return (
    <div className="min-h-screen bg-slate-100 flex">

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

      <main className="flex-1 p-8">
        <h2 className="text-3xl font-bold text-slate-800">
          Dashboard
        </h2>

        <p className="text-slate-500 mt-2">
          Welcome to CampaignIQ Marketing Operations
        </p>

        {loading && (
          <p className="mt-8 text-slate-600">
            Loading dashboard data...
          </p>
        )}

        {error && (
          <p className="mt-8 text-red-600">
            {error}
          </p>
        )}

        {!loading && !error && dashboard && (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mt-8">
            {stats.map((stat) => (
              <div
                key={stat.title}
                className="bg-white p-6 rounded-xl shadow-sm"
              >
                <p className="text-slate-500">{stat.title}</p>

                <h3 className={`text-3xl font-bold mt-3 ${stat.color}`}>
                  {stat.value}
                </h3>
              </div>
            ))}
          </div>
        )}
      </main>

    </div>
  )
}

export default Dashboard
