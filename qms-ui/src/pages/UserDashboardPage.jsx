import UserDashboard from '../components/UserDashboard'

export default function UserDashboardPage({ notify }) {
  return (
    <section className="float-in mx-auto max-w-7xl px-4 pt-8 md:px-6">
      <UserDashboard notify={notify} />
    </section>
  )
}
