document.addEventListener('DOMContentLoaded', () => {
    const body = document.getElementById('usersTable');
    const message = document.getElementById('userMessage');
    const byId = id => document.getElementById(id);
    function renderRoleMix(users) {
        const container = byId('roleMixRows');
        container.replaceChildren();
        byId('roleMixTotal').textContent = String(users.length);
        const roles = [
            ['ADMIN', 'Administrators', 'tone-lilac'],
            ['MAINTENANCE_MANAGER', 'Maintenance managers', 'tone-peach'],
            ['TECHNICIAN', 'Technicians', '']
        ];
        if (!users.length) {
            const empty = document.createElement('p'); empty.className = 'quiet-note'; empty.textContent = 'No user accounts are recorded yet.'; container.append(empty); return;
        }
        const counts = roles.map(([role, label, tone]) => ({ label, tone, value: users.filter(user => user.role === role).length }));
        const maximum = Math.max(...counts.map(item => item.value), 1);
        counts.forEach(item => {
            const row = document.createElement('div'); row.className = 'mix-row'; row.setAttribute('aria-label', `${item.label}: ${item.value}`);
            const label = document.createElement('span'); label.className = 'mix-label'; label.textContent = item.label;
            const track = document.createElement('span'); track.className = 'mix-track'; track.setAttribute('aria-hidden', 'true');
            const fill = document.createElement('span'); fill.className = `mix-fill ${item.tone}`; fill.style.width = `${Math.round(item.value / maximum * 100)}%`; track.append(fill);
            const count = document.createElement('span'); count.className = 'mix-count'; count.textContent = String(item.value);
            row.append(label, track, count); container.append(row);
        });
    }
    function editButton(user) {
        const button=document.createElement('button');button.type='button';button.className='button button-small button-outline';button.textContent='Edit';
        button.addEventListener('click',()=>{byId('editUserId').value=user.id;byId('editDisplayName').value=user.displayName;byId('editUserEmail').value=user.email;byId('editUserRole').value=user.role;byId('editUserDialog').showModal();});
        return button;
    }
    async function load() {
        try {
            const [summary, users] = await Promise.all([forgeops.api('/api/auth/dashboard'), forgeops.api('/api/auth/users')]);
            document.getElementById('totalAccounts').textContent = summary.totalAccounts;
            document.getElementById('managerCount').textContent = summary.maintenanceManagers;
            document.getElementById('technicianCount').textContent = summary.technicians;
            document.getElementById('inactiveCount').textContent = summary.inactiveAccounts;
            document.getElementById('activeCount').textContent = users.filter(user => user.active).length;
            renderRoleMix(users);
            body.replaceChildren();
            document.getElementById('usersEmpty').classList.toggle('hidden', users.length > 0);
            users.forEach(user => {
                const row = document.createElement('tr');
                const name = document.createElement('td'); name.textContent = user.displayName;
                const email = document.createElement('td'); email.textContent = user.email;
                const role = document.createElement('td'); const roleBadge = document.createElement('span');
                roleBadge.className = `status ${user.role.toLowerCase().replaceAll('_', '-')}`;
                roleBadge.textContent = user.role.replaceAll('_', ' '); role.append(roleBadge); row.append(name, email, role);
                const action = document.createElement('td');
                if (user.role !== 'ADMIN') action.append(editButton(user));
                const button = document.createElement('button'); button.className = 'button button-small ' + (user.active ? 'button-outline' : 'button-primary');
                button.textContent = user.active ? 'Deactivate' : 'Activate';
                button.addEventListener('click', async () => {
                    try { await forgeops.api(`/api/auth/users/${user.id}/active`, { method: 'PATCH', body: JSON.stringify({ active: !user.active }) }); await load(); }
                    catch (error) { forgeops.showMessage(message, error.message); }
                });
                action.append(button); row.append(action); body.append(row);
            });
        } catch (error) { forgeops.showMessage(message, error.message); }
    }
    document.getElementById('createUserForm').addEventListener('submit', async event => {
        event.preventDefault();
        try {
            await forgeops.api('/api/auth/users', { method: 'POST', body: JSON.stringify({
                displayName: document.getElementById('displayName').value.trim(), email: document.getElementById('userEmail').value.trim(),
                role: document.getElementById('role').value, password: document.getElementById('userPassword').value
            }) });
            event.target.reset(); forgeops.showMessage(message, 'Account created.', true); await load();
        } catch (error) { forgeops.showMessage(message, error.message); }
    });
    byId('editUserForm').addEventListener('submit',async event=>{
        event.preventDefault();
        try{
            await forgeops.api(`/api/auth/users/${byId('editUserId').value}`,{method:'PUT',body:JSON.stringify({
                displayName:byId('editDisplayName').value.trim(),email:byId('editUserEmail').value.trim(),role:byId('editUserRole').value
            })});
            byId('editUserDialog').close();forgeops.showMessage(message,'Account updated.',true);await load();
        }catch(error){forgeops.showMessage(message,error.message);}
    });
    byId('cancelUserEdit').addEventListener('click',()=>byId('editUserDialog').close());
    load();
});
