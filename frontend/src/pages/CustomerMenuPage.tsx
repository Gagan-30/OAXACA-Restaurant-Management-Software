import {useEffect, useState} from 'react';
import Header from '../components/layout/Header';
import MenuList from '../components/menu/MenuList';
import {getMenuItems} from '../services/menuService.ts';
import type {MenuItem} from '../types/MenuItem';
import './CustomerMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";

const CustomerMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);

    useEffect(() => {
        getMenuItems()
            .then(data => setItems(data.filter(i => i.available)))
            .catch(console.error);
    }, []);

    return (<div className="customer-menu-page">
        <SideNav/>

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
                onAddToBasket={() => {}}
            />
        </main>
    </div>);
};

export default CustomerMenuPage;