const API_URL = '/demo';

// DOM Elements
const userForm = document.getElementById('userForm');
const userIdInput = document.getElementById('userId');
const nameInput = document.getElementById('name');
const emailInput = document.getElementById('email');
const direccionInput = document.getElementById('direccion');
const celularInput = document.getElementById('celular');
const cargoInput = document.getElementById('cargo');
const tableBody = document.getElementById('tableBody');
const formTitle = document.getElementById('formTitle');
const btnCancel = document.getElementById('btnCancel');
const btnSave = document.getElementById('btnSave');
const notification = document.getElementById('notification');

const searchType = document.getElementById('searchType');
const searchInput = document.getElementById('searchInput');
const searchInput2 = document.getElementById('searchInput2');
const searchInput3 = document.getElementById('searchInput3');
const btnSearch = document.getElementById('btnSearch');
const btnReset = document.getElementById('btnReset');

// Mostrar/Ocultar campos dinámicamente según tipo de búsqueda
searchType.addEventListener('change', () => {
    const val = searchType.value;
    searchInput.value = '';
    searchInput2.value = '';
    searchInput3.value = '';

    if (val === 'id' || val === 'email') {
        searchInput2.style.display = 'none';
        searchInput3.style.display = 'none';
        searchInput.placeholder = val === 'id' ? 'Ej. 1' : 'correo@ejemplo.com';
    } else if (val === 'nameAndCargo') {
        searchInput2.style.display = 'inline-block';
        searchInput3.style.display = 'none';
        searchInput.placeholder = 'Nombre...';
        searchInput2.placeholder = 'Cargo...';
    } else if (val === 'nameOrEmailOrCargo') {
        searchInput2.style.display = 'inline-block';
        searchInput3.style.display = 'inline-block';
        searchInput.placeholder = 'Nombre...';
        searchInput2.placeholder = 'Email...';
        searchInput3.placeholder = 'Cargo...';
    }
});

// State
let isEditing = false;

// Initialize
document.addEventListener('DOMContentLoaded', loadUsers);

// Load all users
async function loadUsers() {
    try {
        const response = await fetch(`${API_URL}/all`);
        const data = await response.json();
        renderTable(data);
    } catch (error) {
        showNotification('Error al cargar usuarios', 'error');
    }
}

// Render Table
function renderTable(users) {
    tableBody.innerHTML = '';
    
    // Si users no es un arreglo (ej: es un solo usuario devuelto por ID), lo convertimos
    if (!Array.isArray(users)) {
        if(users && Object.keys(users).length !== 0) users = [users];
        else users = []; 
    }

    if (users.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="7" style="text-align:center; padding: 2rem; color: var(--text-muted);">No se encontraron usuarios.</td></tr>';
        return;
    }

    users.forEach(user => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>#${user.id}</td>
            <td style="font-weight: 600;">${user.name}</td>
            <td>${user.email}</td>
            <td>${user.direccion || ''}</td>
            <td>${user.celular || ''}</td>
            <td><span style="background: #fdf2f8; border: 1px solid #fbcfe8; padding: 0.25rem 0.75rem; border-radius: 2rem; font-size: 0.85rem; color: #db2777; font-weight: 600; display: inline-block;">${user.cargo || 'N/A'}</span></td>
            <td class="actions-cell">
                <button class="btn-edit" onclick='editUser(${JSON.stringify(user).replace(/'/g, "&#39;")})'>✏️ Editar</button>
                <button class="btn-danger" onclick="deleteUser(${user.id})">🗑️ Eliminar</button>
            </td>
        `;
        tableBody.appendChild(tr);
    });
}

// Save or Update User
userForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    // Preparar datos tal como los espera Spring (@RequestParam requiere x-www-form-urlencoded)
    const formData = new URLSearchParams();
    formData.append('name', nameInput.value);
    formData.append('email', emailInput.value);
    formData.append('direccion', direccionInput.value);
    formData.append('celular', celularInput.value);
    formData.append('cargo', cargoInput.value);

    let url = `${API_URL}/add`;
    let method = 'POST';

    if (isEditing) {
        url = `${API_URL}/update`;
        method = 'PUT';
        formData.append('id', userIdInput.value);
    }

    try {
        const response = await fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: formData.toString()
        });

        const result = await response.text();
        
        if (response.ok) {
            showNotification(isEditing ? '🎉 ¡Usuario actualizado exitosamente!' : '🚀 ¡Usuario creado exitosamente!', 'success');
            resetForm();
            loadUsers();
        } else {
            // El servidor devolvió errores de validación — los mostramos en el banner
            showNotification('⚠️ Errores de validación:\n' + result, 'error');
        }
    } catch (error) {
        showNotification('❌ Error de conexión con el servidor', 'error');
    }
});

// Edit Mode
window.editUser = function(user) {
    isEditing = true;
    formTitle.innerHTML = '✏️ Editar Usuario';
    btnSave.innerHTML = '✨ Actualizar Cambios';
    btnCancel.classList.remove('hidden');

    userIdInput.value = user.id;
    nameInput.value = user.name;
    emailInput.value = user.email;
    direccionInput.value = user.direccion || '';
    celularInput.value = user.celular || '';
    cargoInput.value = user.cargo || '';
    
    // Scroll arriba para móviles
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

// Reset Form
function resetForm() {
    isEditing = false;
    formTitle.innerHTML = '✨ Nuevo Usuario';
    btnSave.innerHTML = '✨ Guardar Usuario';
    btnCancel.classList.add('hidden');
    userForm.reset();
    userIdInput.value = '';
}

btnCancel.addEventListener('click', resetForm);

// Delete User
window.deleteUser = async function(id) {
    if (!confirm('¿Estás seguro de que deseas eliminar a este usuario? 🗑️')) return;

    try {
        const response = await fetch(`${API_URL}/delete?id=${id}`, {
            method: 'DELETE'
        });
        
        if (response.ok) {
            showNotification('Usuario eliminado 🗑️', 'success');
            loadUsers();
            if(isEditing && userIdInput.value == id) resetForm();
        }
    } catch (error) {
        showNotification('Error al eliminar', 'error');
    }
}

// Search Users
btnSearch.addEventListener('click', async () => {
    const type = searchType.value;
    const term = searchInput.value.trim();
    const term2 = searchInput2.value.trim();
    const term3 = searchInput3.value.trim();

    if (!term) {
        loadUsers();
        return;
    }

    try {
        let url = '';
        if (type === 'id') {
            url = `${API_URL}/find/id?id=${term}`;
        } else if (type === 'email') {
            url = `${API_URL}/find/email?email=${term}`;
        } else if (type === 'nameAndCargo') {
            url = `${API_URL}/find/nameAndCargo?name=${term}&cargo=${term2}`;
        } else if (type === 'nameOrEmailOrCargo') {
            url = `${API_URL}/find/nameOrEmailOrCargo?name=${term}&email=${term2}&cargo=${term3}`;
        }

        const response = await fetch(url);
        
        if(response.ok) {
             const data = await response.json();
             renderTable(data);
        } else {
             renderTable([]);
        }
    } catch (error) {
        renderTable([]);
    }
});

btnReset.addEventListener('click', () => {
    searchInput.value = '';
    searchInput2.value = '';
    searchInput3.value = '';
    loadUsers();
});

// Notification System
// Soporta mensajes multi-línea (errores de validación separados por \n)
function showNotification(msg, type) {
    notification.innerHTML = '';

    // Separamos líneas para mostrarlas como lista dentro del banner
    const lines = msg.split('\n').filter(l => l.trim() !== '');
    if (lines.length === 1) {
        notification.textContent = lines[0];
    } else {
        // Primera línea como encabezado, el resto como lista
        const title = document.createElement('div');
        title.style.marginBottom = '0.4rem';
        title.textContent = lines[0];
        notification.appendChild(title);

        const ul = document.createElement('ul');
        ul.style.cssText = 'text-align:left; padding-left:1.2rem; margin:0;';
        lines.slice(1).forEach(line => {
            const li = document.createElement('li');
            li.textContent = line;
            ul.appendChild(li);
        });
        notification.appendChild(ul);
    }

    notification.className = `notification notif-${type}`;

    // Los errores de validación se quedan 6 segundos para que el usuario los pueda leer
    const duration = type === 'error' ? 6000 : 3000;
    setTimeout(() => {
        notification.classList.add('hidden');
    }, duration);
}
