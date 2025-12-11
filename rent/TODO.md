# TODO List for Implementing Owner Panel and Admin Panel Features

## Owner Panel Features
- [ ] Create Owner Dashboard with summary stats (total equipment, active bookings, income)
- [ ] Add View Payments for owners (show payments received for their equipment)
- [ ] Add View Feedback for owners (show feedback on their equipment)
- [ ] Update dashboard.html to show owner-specific summary cards

## Admin Panel Features
- [ ] Expand AdminController with all admin features
- [ ] Add User Management (view all users, block/delete users)
- [ ] Add Equipment Management (approve/remove listings)
- [ ] Add View All Payments (system-wide payments)
- [ ] Add Generate Reports (revenue, popular equipment, active users)
- [ ] Add Handle Complaints/Reviews (delete fake feedback)
- [ ] Update admin_panel.html with all admin features
- [ ] Create new admin templates as needed

## Service Layer Updates
- [ ] Add methods to PaymentService for owner payments and admin reports
- [ ] Add methods to FeedbackService for admin complaint handling
- [ ] Add methods to UserService for admin user management

## Template Updates
- [ ] Update dashboard.html for owner summary
- [ ] Update admin_panel.html with comprehensive admin features
- [ ] Create admin_user_manage.html
- [ ] Create admin_reports.html
- [ ] Create admin_payments.html
- [ ] Create admin_feedback_manage.html

## Security Updates
- [ ] Ensure proper role-based access for all new endpoints
