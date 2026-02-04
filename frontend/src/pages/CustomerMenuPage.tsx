import {useState} from 'react';
import Header from '../components/layout/Header';
import MenuList from '../components/menu/MenuList';
import type {MenuItem} from '../types/MenuItem';
import './CustomerMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";

const initialMenuItems: MenuItem[] = [
    {id: '1', name: 'Food 1', price: 8.5, available: true, description: 'Food Description 1', category: 'Appetizers', allergens: ['Gluten']},
    {id: '2', name: 'Food 2', price: 9, available: true, description: 'Food Description 2', category: 'Appetizers', allergens: []},
    {id: '3', name: 'Food 3', price: 4.5, available: false, description: 'Food Description 3', category: 'Appetizers', allergens: []},
];

const CustomerMenuPage = () => {
    const [items] = useState<MenuItem[]>(initialMenuItems);

    return (<div className="customer-menu-page">
        <SideNav />

        <main className="customer-menu-content">
            <Header
                title="Menu"
                subtitle="Please inform staff of any allergies"
            />

            {/* Only show available items */}
            <MenuList
                items={items.filter(item => item.available)}
                setItems={() => {
                }}
                readonly
            />
        </main>
    </div>);
};

export default CustomerMenuPage;