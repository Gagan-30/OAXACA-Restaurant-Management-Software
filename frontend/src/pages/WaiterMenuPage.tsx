import {useState} from 'react';
import SideNav from '../components/layout/SideNav';
import Header from '../components/layout/Header';
import AddItem from '../components/layout/AddItem';
import MenuList from '../components/menu/MenuList';
import { addMenuItem } from '../services/menuService.ts';
import type {MenuItem} from '../types/MenuItem';
import './WaiterMenuPage.css';

const initialMenuItems: MenuItem[] = [
    {id: '1', name: 'Food 1', price: 8.5, available: true, description: 'Food Description 1', category: 'Appetizers', allergens: ['Gluten']},
    {id: '2', name: 'Food 2', price: 9, available: true, description: 'Food Description 2', category: 'Appetizers', allergens: []},
    {id: '3', name: 'Food 3', price: 4.5, available: false, description: 'Food Description 3', category: 'Appetizers', allergens: []},
];

const WaiterMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>(initialMenuItems);

    const addItemHandler = async (data: Omit<MenuItem, 'id'>) => {
        try {
            // Call backend to save item
            const savedItem = await addMenuItem(data);

            // Update local state with saved item (which now has an ID from the backend)
            setItems(prev => [...prev, savedItem]);
        } catch (error) {
            console.error('Failed to add menu item:', error);
        }
    };


    return (<div className="waiter-menu-page">
        <SideNav/>

        <main className="menu-main-content">
            <Header title="Menu Management" subtitle="Manage menu"/>
            <AddItem onAdd={addItemHandler}/>
            <MenuList items={items} setItems={setItems}/>
        </main>
    </div>);
};

export default WaiterMenuPage;